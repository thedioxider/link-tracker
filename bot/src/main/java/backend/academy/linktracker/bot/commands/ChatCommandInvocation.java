package backend.academy.linktracker.bot.commands;

public record ChatCommandInvocation(ChatCommand delegate, String body) {
    public void action() {
        delegate.action(body);
    }
}
