package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.client.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import backend.academy.linktracker.bot.util.Parsing;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UntrackChatCommand implements StatelessChatCommand {
    private final TelegramLoggedBot loggedBot;
    private final ScrapperClient scrapperClient;

    @Override
    public void handle(@NonNull Message message) {
        long chatId = message.chat().id();
        String[] args = message.text().split("\\s+");
        if (args.length < 2) {
            // TODO: let user choose from existing links
            loggedBot.sendMessage(
                    new SendMessage(chatId, "Прикрепите ссылку к команде:\n<code>/untrack https://...</code>")
                            .parseMode(ParseMode.HTML));
            return;
        }
        Optional<URI> url = Parsing.parseUrl(args[1]);
        if (url.isEmpty()) {
            loggedBot.sendMessage(new SendMessage(chatId, "Неверный формат ссылки"));
            return;
        }
        try {
            scrapperClient.untrackLink(
                    chatId, new RemoveLinkRequest(url.orElseThrow().toString()));
            loggedBot.sendMessage(new SendMessage(chatId, "Ссылка больше не отслеживается"));
        } catch (ScrapperUpdateError e) {
            String errorText =
                    switch (e.getCode()) {
                        case 404 -> {
                            if (e.getExceptionName().endsWith("ChatNotFoundException")) {
                                yield "Перед использованием бота зарегистрируйтесь: /start";
                            } else if (e.getExceptionName().endsWith("LinkNotTrackedException")) {
                                yield "Ссылка и так не отслеживается";
                            }
                            yield "Чат или ссылка не найдены";
                        }
                        default -> null;
                    };
            if (errorText != null) {
                loggedBot.sendMessage(new SendMessage(chatId, errorText).parseMode(ParseMode.HTML));
            }
        }
    }

    @Override
    public String name() {
        return "untrack";
    }

    @Override
    public String description() {
        return "Прекратить отслеживать ссылку";
    }
}
