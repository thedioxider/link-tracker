package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.GetMe;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.GetMeResponse;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramBotListener {
    private final TelegramBot bot;
    private final TelegramLoggedBot loggedBot;
    private final TelegramProperties telegramProperties;
    private final ChatCommandRegistry commandRegistry;

    @EventListener(ApplicationReadyEvent.class)
    @Order(1)
    void verifyTelegram() {
        GetMeResponse response = bot.execute(new GetMe());
        if (!response.isOk()) {
            log.atError()
                    .addKeyValue("response.code", response.errorCode())
                    .addKeyValue("response.message", response.description())
                    .log("Cannot reach Telegram API");
            throw new IllegalStateException("Cannot reach Telegram API");
        }
        User me = response.user();
        if (!Objects.equals(me.username(), telegramProperties.getBotUsername())) {
            log.atInfo().addKeyValue("username", me.username()).log("Bot username updated");
            telegramProperties.setBotUsername(me.username());
            commandRegistry.updateCommandPatterns();
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(2)
    void setMyCommands() {
        loggedBot.setMyCommands(new SetMyCommands(commandRegistry.getCommands().values().stream()
                .filter(command -> Objects.equals(command.prefix(), "/"))
                .map(command -> new BotCommand(command.name(), command.description()))
                .toArray(BotCommand[]::new)));
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(3)
    void listenUpdates() {
        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                Message message = update.message();
                if (message == null || message.text() == null || message.text().isBlank()) continue;
                String text = message.text();
                commandRegistry.parseString(text).ifPresent(invocation -> {
                    log.atInfo()
                            .addKeyValue(
                                    "command",
                                    invocation.delegate().prefix()
                                            + invocation.delegate().name())
                            .addKeyValue("body", invocation.body())
                            .addKeyValue("command_class", invocation.delegate()::getClass)
                            .log("Command invocation");
                    invocation.handle(message);
                });
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
        log.atInfo().log("Bot is listening!");
    }
}
