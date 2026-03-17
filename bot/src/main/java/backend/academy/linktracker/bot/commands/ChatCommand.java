package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;

public interface ChatCommand {
    default String prefix() {
        return "/";
    }

    String name();

    String description();

    void handle(String body, Message message);
}
