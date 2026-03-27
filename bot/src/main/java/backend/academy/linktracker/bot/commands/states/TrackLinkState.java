package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.commands.CancelChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.StatefulChatCommand;
import backend.academy.linktracker.bot.commands.StatelessChatCommand;
import backend.academy.linktracker.bot.commands.SubmitChatCommand;
import backend.academy.linktracker.bot.commands.TrackChatCommand;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import backend.academy.linktracker.bot.util.Parsing;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.web.util.HtmlUtils;

@Slf4j
@JsonTypeName("TRACK_LINK")
public record TrackLinkState(@Nullable URI url, Set<String> tags) implements ChatState {
    public TrackLinkState {
        tags = Set.copyOf(tags);
    }

    public static TrackLinkState from(ChatContext context, Message commandMessage) {
        Optional<ChatCommand> command = context.commandRegistry().parseString(commandMessage.text());
        URI url = null;
        if (command.isEmpty() || !(command.orElseThrow() instanceof TrackChatCommand)) {
            throw new IllegalStateException("Transition to track state is not from track command");
        }
        String[] args = commandMessage.text().split("\\s+");
        if (args.length >= 2) {
            url = Parsing.parseUrl(args[1]).orElse(null);
        }

        TrackLinkState state = new TrackLinkState(url, new HashSet<>());

        long chatId = commandMessage.chat().id();
        if (url == null) {
            state.sendLinkGreetingMessage(context, chatId);
        } else {
            state.sendTagMessage(context, chatId);
        }
        return state;
    }

    private void sendLinkGreetingMessage(ChatContext context, long chatId) {
        context.loggedBot().sendMessage(new SendMessage(chatId, """
            🔗 Отправьте отслеживаемую ссылку

            <b>/cancel</b> ~ Отменить
            """).parseMode(ParseMode.HTML));
    }

    private void sendTagMessage(ChatContext context, long chatId) {
        StringBuilder sb = new StringBuilder();
        sb.append("\uD83D\uDCCC ");
        // TODO: let user choose tags from existing ones
        if (tags.isEmpty()) {
            sb.append("Пока не добавлено ни одного тега.\n\n");
        } else {
            sb.append("Добавлены теги:\n");
            sb.append(tags.stream().map(s -> "~ <i>" + s + "</i>").collect(Collectors.joining("\n")));
            sb.append("\n\n");
        }
        // TODO: inline keyboard controls instead of commands
        sb.append("""
            <b>/submit</b> ~ Подписаться на <a href="%s">ссылку</a>
            <b>/cancel</b> ~ Отменить
            """.formatted(url));
        context.loggedBot().sendMessage(new SendMessage(chatId, sb.toString()).parseMode(ParseMode.HTML));
    }

    private void trackLink(ChatContext context, long chatId) {
        if (url == null) return;
        try {
            context.scrapperClient()
                    .trackLink(chatId, new AddLinkRequest(url, tags.stream().toList(), List.of()));
            context.loggedBot()
                    .sendMessage(
                            new SendMessage(chatId, "<a href=\"%s\">Ссылка</a> теперь отслеживается".formatted(url))
                                    .parseMode(ParseMode.HTML));
        } catch (ScrapperUpdateError e) {
            String errorText =
                    switch (e.getCode()) {
                        // TODO: first check if chat is registered, then handle user inputs
                        case 404 -> "Перед использованием бота зарегистрируйтесь: /start";
                        case 409 -> "<a href=\"%s\">Ссылка</a> уже отслеживается".formatted(url.toString());
                        default -> null;
                    };
            if (errorText != null) {
                context.loggedBot().sendMessage(new SendMessage(chatId, errorText).parseMode(ParseMode.HTML));
            }
        }
    }

    private ChatState handleTags(ChatContext context, Message message) {
        Set<String> updatedTags = new HashSet<>(tags);
        long chatId = message.chat().id();
        Set<String> wrongTags = new HashSet<>();
        for (String tag : message.text().strip().split("\\s*,\\s*|\\s+")) {
            if (Parsing.TAG_PATTERN.matcher(tag).find()) {
                updatedTags.add(tag);
            } else {
                if (!tag.isBlank()) {
                    wrongTags.add(tag);
                }
            }
        }
        if (!wrongTags.isEmpty()) {
            context.loggedBot()
                    .sendMessage(new SendMessage(chatId, """
                        Неверный формат тегов: %s
                        Не используйте специальных символов и разделите теги пробелами.
                        """.formatted(wrongTags.stream()
                                    .map(tag -> "\"<i>" + HtmlUtils.htmlEscape(tag) + "</i>\"")
                                    .collect(Collectors.joining(", "))))
                            .parseMode(ParseMode.HTML));
        }
        TrackLinkState newState = new TrackLinkState(url, updatedTags);
        newState.sendTagMessage(context, chatId);
        return newState;
    }

    @Override
    public ChatState handleMessage(ChatContext context, Message message) {
        long chatId = message.chat().id();
        Optional<ChatCommand> command = context.commandRegistry().parseString(message.text());
        if (command.isPresent()) {
            switch (command.orElseThrow()) {
                case TrackChatCommand _, SubmitChatCommand _ -> trackLink(context, chatId);
                case CancelChatCommand _ ->
                    context.loggedBot().sendMessage(new SendMessage(chatId, "Отслеживание команды отменено"));
                case StatelessChatCommand _, StatefulChatCommand _ -> {
                    context.loggedBot().sendMessage(new SendMessage(chatId, "Отслеживание команды отменено"));
                    DefaultState state = new DefaultState();
                    return state.handleMessage(context, message, true);
                }
            }
            return new DefaultState();
        }
        if (url == null) {
            Optional<URI> parsedUri = Parsing.parseUrl(message.text());
            if (parsedUri.isPresent()) {
                TrackLinkState newState = new TrackLinkState(parsedUri.orElseThrow(), tags);
                newState.sendTagMessage(context, chatId);
                return newState;
            } else {
                context.loggedBot().sendMessage(new SendMessage(chatId, "Некорректный формат ссылки."));
                return this;
            }
        } else {
            return handleTags(context, message);
        }
    }
}
