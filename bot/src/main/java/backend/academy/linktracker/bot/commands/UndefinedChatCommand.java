package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;

public class UndefinedChatCommand implements ChatCommand {
    private final String name;

    UndefinedChatCommand(String name) throws IllegalArgumentException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Empty command name");
        }
        this.name = name;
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
    public void handle(String body, Message message) {}
}
