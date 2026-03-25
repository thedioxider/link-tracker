package backend.academy.linktracker.bot.commands;

public sealed interface StatefulChatCommand extends ChatCommand permits TrackChatCommand {}
