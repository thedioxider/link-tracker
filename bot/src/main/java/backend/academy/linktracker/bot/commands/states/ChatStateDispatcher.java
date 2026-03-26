package backend.academy.linktracker.bot.commands.states;

import com.pengrad.telegrambot.model.Message;

public interface ChatStateDispatcher {
    void dispatchMessage(long chatId, Message message);
}
