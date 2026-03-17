package backend.academy.linktracker.bot.commands;

public interface ChatCommand {
    String command();
    String description();
    void action(String body);
}
