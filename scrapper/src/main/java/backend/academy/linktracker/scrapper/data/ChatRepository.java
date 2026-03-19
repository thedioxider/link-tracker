package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;

public interface ChatRepository {
    void register(long chatId) throws ChatAlreadyExistsException;

    void delete(long chatId) throws ChatNotFoundException;

    boolean exists(long chatId);
}
