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
        if (chatRepository.existsByChatId(chatId)) {
            throw new ChatAlreadyExistsException(chatId);
        }
        chatRepository.save(chatId);
    }

    public void delete(long chatId) throws ChatNotFoundException {
        if (!chatRepository.existsByChatId(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
        chatRepository.deleteByChatId(chatId);
    }
}