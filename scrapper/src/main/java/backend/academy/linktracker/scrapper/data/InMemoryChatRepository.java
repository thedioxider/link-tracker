package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class InMemoryChatRepository implements ChatRepository {
    private final Set<Long> chats = ConcurrentHashMap.newKeySet();

    @Override
    public void register(long chatId) throws ChatAlreadyExistsException {
        if (!chats.add(chatId)) {
            throw new ChatAlreadyExistsException(chatId);
        }
    }

    @Override
    public void delete(long chatId) throws ChatNotFoundException {
        if (!chats.remove(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }

    @Override
    public boolean exists(long chatId) {
        return chats.contains(chatId);
    }
}
