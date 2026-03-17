package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;

public record ChatCommandInvocation(ChatCommand delegate, String body) {
    public void handle(Message message) {
        delegate.handle(body, message);
    }
}
