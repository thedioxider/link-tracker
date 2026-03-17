package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.commands.ChatCommandInvocation;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class TelegramBotListener {
    private final TelegramBot telegramBot;
    private final ChatCommandRegistry commandRegistry;

    TelegramBotListener(TelegramBot telegramBot, ChatCommandRegistry commandRegistry) {
        this.telegramBot = telegramBot;
        this.commandRegistry = commandRegistry;
    }

    @EventListener(ApplicationReadyEvent.class)
    void listenCommands() {
        telegramBot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                Message message = update.message();
                if (message == null || message.text() == null || message.text().isBlank()) continue;
                String text = message.text();
                commandRegistry.parseString(text).ifPresent(ChatCommandInvocation::action);
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }
}
