package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import java.util.Optional;

public interface ChatRepository {
    Optional<ChatDTO> save(long chatId);

    Optional<ChatDTO> findByChatId(long chatId);

    boolean existsByChatId(long chatId);

    Optional<ChatDTO> deleteByChatId(long chatId);
}
