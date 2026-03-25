package backend.academy.linktracker.bot.commands;

public sealed interface ChatCommand permits StatelessChatCommand, StatefulChatCommand {
    default boolean documented() {
        return true;
    }

    String name();

    String description();
}
