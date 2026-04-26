package backend.academy.linktracker.bot.data;

import backend.academy.linktracker.bot.commands.states.ChatState;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Deprecated
@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "INMEMORY")
public class InMemoryChatStateRepository implements ChatStateRepository {
    private final Map<Long, ChatState> states = new ConcurrentHashMap<>();

    @Override
    public void save(long chatId, ChatState state) {
        states.put(chatId, state);
    }

    @Override
    public Optional<ChatState> findByChatId(long chatId) {
        return Optional.ofNullable(states.get(chatId));
    }

    @Override
    public void deleteByChatId(long chatId) {
        states.remove(chatId);
    }
}
