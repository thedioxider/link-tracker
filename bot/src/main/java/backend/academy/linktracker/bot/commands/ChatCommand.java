package backend.academy.linktracker.bot.commands;

public sealed interface ChatCommand permits StatelessChatCommand, StatefulChatCommand {
    String name();

    String description();
}
