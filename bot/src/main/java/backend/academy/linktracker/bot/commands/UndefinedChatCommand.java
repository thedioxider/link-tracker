package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import org.jspecify.annotations.NonNull;

public class UndefinedChatCommand implements ChatCommand {
    private final String name;
    private final TelegramBot bot;

    UndefinedChatCommand(String name, TelegramBot bot) throws IllegalArgumentException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Empty command name");
        }
        this.name = name;
        this.bot = bot;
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
    public void handle(String body, @NonNull Message message) {}
}
