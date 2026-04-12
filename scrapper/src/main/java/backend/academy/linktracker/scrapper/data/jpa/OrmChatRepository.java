package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.ChatRepository;
import backend.academy.linktracker.scrapper.data.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmChatRepository implements ChatRepository {
    private final JpaChatRepository jpa;

    @Override
    @Transactional
    public Optional<ChatDTO> save(long chatId) {
        if (jpa.existsById(chatId)) {
            return Optional.empty();
        }
        jpa.save(new ChatEntity(chatId));
        return Optional.of(new ChatDTO(chatId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChatDTO> findByChatId(long chatId) {
        return jpa.findById(chatId).map(e -> new ChatDTO(e.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByChatId(long chatId) {
        return jpa.existsById(chatId);
    }

    @Override
    @Transactional
    public Optional<ChatDTO> deleteByChatId(long chatId) {
        return jpa.findById(chatId).map(entity -> {
            jpa.delete(entity);
            return new ChatDTO(entity.getId());
        });
    }
}
