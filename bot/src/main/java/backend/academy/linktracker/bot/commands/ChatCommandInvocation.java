package backend.academy.linktracker.bot.commands;

public record ChatCommandInvocation(ChatCommand delegate, String body) {
    void action() {
        delegate.action(body);
    }
}
