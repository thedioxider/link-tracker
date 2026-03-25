package backend.academy.linktracker.bot.commands.states;

import com.pengrad.telegrambot.model.Message;

public sealed interface ChatStateHandler permits DefaultChatStateHandler, TrackStateHandler {
    void handleMessage(Message message);
}
