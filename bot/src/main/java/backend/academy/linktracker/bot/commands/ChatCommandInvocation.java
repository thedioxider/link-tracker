package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;
import org.jspecify.annotations.NonNull;

public record ChatCommandInvocation(ChatCommand delegate, String body) {
    public void handle(@NonNull Message message) {
        delegate.handle(body, message);
    }
}
