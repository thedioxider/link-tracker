package backend.academy.linktracker.bot.commands;

public interface ChatCommand {
    default String prefix() {
        return "/";
    }

    String name();

    String description();

    void action(String body);
}
