package backend.academy.linktracker.bot.commands;

public class UndefinedChatCommand implements ChatCommand {
    private final String command;

    UndefinedChatCommand(String command) throws IllegalArgumentException {
        if (command == null || command.isBlank()) {
            throw new IllegalArgumentException("Empty command body");
        }
        this.command = command;
    }

    @Override
    public String command() {
        return command;
    }

    @Override
    public String description() {
        return "Undefined";
    }

    @Override
    public void action(String body) {}
}
