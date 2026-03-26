package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.commands.CancelChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.StatelessChatCommand;
import backend.academy.linktracker.bot.commands.SubmitChatCommand;
import backend.academy.linktracker.bot.commands.TrackChatCommand;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.web.util.HtmlUtils;

@Slf4j
public final class TrackStateHandler implements ChatStateHandler {
    private static final Pattern TAG_PATTERN = Pattern.compile("^[\\w0-9_-]+$");

    private final ChatContext context;

    @Nullable
    private URI url;

    private final Set<String> tags = ConcurrentHashMap.newKeySet();

    public TrackStateHandler(ChatContext context, Message commandMessage) {
        this.context = context;
        Optional<ChatCommand> command = context.commandRegistry().parseString(commandMessage.text());
        if (command.isEmpty() || !(command.get() instanceof TrackChatCommand)) {
            throw new IllegalStateException("Transition to track state is not from track command");
        }
        String[] args = commandMessage.text().split("\\s+");
        if (args.length >= 2) {
            parseUrl(args[1]).ifPresent(value -> this.url = value);
        }

        long chatId = commandMessage.chat().id();
        if (url == null) {
            sendLinkGreetingMessage(chatId);
        } else {
            sendTagMessage(chatId);
        }
    }

    private Optional<URI> parseUrl(String s) {
        String normalized = s.contains("://") ? s : "https://" + s;
        try {
            URI uri = new URI(normalized);
            String scheme = uri.getScheme();
            if (scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    && uri.getHost() != null) {
                return Optional.of(uri);
            }
        } catch (URISyntaxException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    private void sendLinkGreetingMessage(long chatId) {
        context.loggedBot().sendMessage(new SendMessage(chatId, """
            🔗 Отправьте отслеживаемую ссылку

            /cancel ~ Отменить
            """));
    }

    private void sendTagMessage(long chatId) {
        StringBuilder sb = new StringBuilder();
        sb.append("\uD83D\uDCCC ");
        if (tags.isEmpty()) {
            sb.append("Пока не добавлено ни одного тега.\n\n");
        } else {
            sb.append("Добавлены теги:\n");
            sb.append(tags.stream().map(s -> "<i>" + s + "</i>").collect(Collectors.joining(" ~ ")));
            sb.append("\n\n");
        }
        sb.append("""
            /submit ~ Подписаться на ссылку: %s
            /cancel ~ Отменить
            """.formatted(url));
        context.loggedBot().sendMessage(new SendMessage(chatId, sb.toString()).parseMode(ParseMode.HTML));
    }

    private void trackLink(long chatId) {
        if (url == null) return;
        try {
            context.scrapperClient()
                    .trackLink(chatId, new AddLinkRequest(url, tags.stream().toList(), List.of()));
        } catch (ScrapperUpdateError e) {
            String errorText =
                    switch (e.getCode()) {
                        case 404 -> {
                            context.stateRepository().clearChatState(chatId);
                            yield "Перед использованием бота зарегистрируйтесь: /start";
                        }
                        case 409 -> {
                            context.stateRepository().clearChatState(chatId);
                            yield "Ссылка %s уже отслеживается".formatted(url.toString());
                        }
                        default -> null;
                    };
            if (errorText != null) {
                context.loggedBot().sendMessage(new SendMessage(chatId, errorText).parseMode(ParseMode.HTML));
            }
        }
    }

    private void handleTags(Message message) {
        long chatId = message.chat().id();
        Set<String> wrongTags = new HashSet<>();
        for (String tag : message.text().strip().split("\\s*,\\s*|\\s+")) {
            if (TAG_PATTERN.matcher(tag).find()) {
                tags.add(tag);
            } else {
                wrongTags.add(tag);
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
        sendTagMessage(chatId);
    }

    @Override
    public void handleMessage(Message message) {
        long chatId = message.chat().id();
        Optional<ChatCommand> command = context.commandRegistry().parseString(message.text());
        if (command.isPresent()) {
            switch (command.get()) {
                case StatelessChatCommand c -> {
                    c.handle(message);
                    context.stateRepository().clearChatState(chatId);
                }
                case CancelChatCommand _ -> context.stateRepository().clearChatState(chatId);
                case TrackChatCommand _, SubmitChatCommand _ -> {
                    trackLink(chatId);
                    context.stateRepository().clearChatState(chatId);
                }
            }
            return;
        }
        if (url == null) {
            parseUrl(message.text())
                    .ifPresentOrElse(
                            uri -> {
                                url = uri;
                                sendTagMessage(chatId);
                            },
                            () -> context.loggedBot()
                                    .sendMessage(new SendMessage(chatId, "Некорректный формат ссылки.")));
        } else {
            handleTags(message);
        }
    }
}
