package backend.academy.linktracker.bot.commands.states;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InMemoryChatStateRepository implements ChatStateRepository {
    private final ObjectProvider<ChatContext> context;

    private final Map<Long, ChatStateHandler> states = new ConcurrentHashMap<>();

    @Override
    public ChatStateHandler getChatState(long id) {
        return states.getOrDefault(id, new DefaultChatStateHandler(context.getObject()));
    }

    @Override
    public void setChatState(long id, ChatStateHandler stateHandler) {
        states.put(id, stateHandler);
    }

    @Override
    public void clearChatState(long id) {
        states.remove(id);
    }
}
