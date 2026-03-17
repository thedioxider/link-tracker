package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;
import org.jspecify.annotations.NonNull;

public interface ChatCommand {
    default String prefix() {
        return "/";
    }

    String name();

    String description();

    void handle(String body, @NonNull Message message);
}
