package backend.academy.linktracker.bot.commands.states;

import com.pengrad.telegrambot.model.Message;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InMemoryChatStateDispatcher implements ChatStateDispatcher {
    private final ChatContext chatContext;

    private final Map<Long, ChatState> states = new ConcurrentHashMap<>();

    @Override
    public void dispatchMessage(long chatId, Message message) {
        ChatState state = states.getOrDefault(chatId, new DefaultState());
        states.put(chatId, state.handleMessage(chatContext, message));
    }
}
