package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramMessageSender;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import org.jspecify.annotations.NonNull;

public class UndefinedChatCommand implements ChatCommand {
    private final String name;
    private final TelegramMessageSender messageSender;

    UndefinedChatCommand(String name, TelegramMessageSender messageSender) throws IllegalArgumentException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Empty command name");
        }
        this.name = name;
        this.messageSender = messageSender;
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
    public void handle(String body, @NonNull Message message) {
        long chatId = message.chat().id();
        messageSender.send(new SendMessage(chatId, """
            ⚠️ Неизвестная команда: <code>%s%s</code>

            Список доступных команд: /help
            """.formatted(prefix(), name())).parseMode(ParseMode.HTML));
    }
}
