package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;

    public boolean exists(long chatId) {
        return chatRepository.existsByChatId(chatId);
    }

    public void register(long chatId) throws ChatAlreadyExistsException {
        if (chatRepository.save(chatId).isEmpty()) {
            throw new ChatAlreadyExistsException(chatId);
        }
    }

    public void delete(long chatId) throws ChatNotFoundException {
        if (chatRepository.deleteByChatId(chatId).isEmpty()) {
            throw new ChatNotFoundException(chatId);
        }
    }
}
