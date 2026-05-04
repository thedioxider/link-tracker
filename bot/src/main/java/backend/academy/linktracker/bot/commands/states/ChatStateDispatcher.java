package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.data.ChatStateRepository;
import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatStateDispatcher {
    private final ChatContext chatContext;
    private final ChatStateRepository chatStateRepository;

    public void dispatchMessage(long chatId, Message message) {
        ChatState state = chatStateRepository.findByChatId(chatId).orElseGet(DefaultState::new);
        ChatState newState = state.handleMessage(chatContext, message);
        if (newState instanceof DefaultState) {
            chatStateRepository.deleteByChatId(chatId);
        } else {
            chatStateRepository.save(chatId, newState);
        }
    }
}
