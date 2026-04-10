package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import org.jspecify.annotations.NonNull;

public final class UndefinedChatCommand implements StatelessChatCommand {
    private final String name;
    private final TelegramLoggedBot loggedBot;

    UndefinedChatCommand(String name, TelegramLoggedBot loggedBot) throws IllegalArgumentException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Empty command name");
        }
        this.name = name;
        this.loggedBot = loggedBot;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        return "Undefined";
    }

    @Override
    public void handle(@NonNull Message message) {
        long chatId = message.chat().id();
        loggedBot.sendMessage(
                new SendMessage(chatId, """
            <b>⚠️ Неизвестная команда:</b> <code>%s%s</code>

            Список доступных команд: /help
            """.formatted(ChatCommandRegistry.PREFIX, name())).parseMode(ParseMode.HTML));
    }
}
