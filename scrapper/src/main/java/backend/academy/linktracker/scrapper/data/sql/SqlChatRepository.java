package backend.academy.linktracker.scrapper.data.sql;

import backend.academy.linktracker.scrapper.data.ChatRepository;
import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "SQL")
@RequiredArgsConstructor
public class SqlChatRepository implements ChatRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Optional<ChatDTO> save(long chatId) {
        try {
            jdbcClient
                    .sql("INSERT INTO chats (chat_id) VALUES (:chatId)")
                    .param("chatId", chatId)
                    .update();
            return Optional.of(new ChatDTO(chatId));
        } catch (DuplicateKeyException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ChatDTO> findByChatId(long chatId) {
        return jdbcClient
                .sql("SELECT chat_id FROM chats WHERE chat_id = :chatId")
                .param("chatId", chatId)
                .query((rs, _) -> new ChatDTO(rs.getLong("chat_id")))
                .optional();
    }

    @Override
    public boolean existsByChatId(long chatId) {
        return jdbcClient
                .sql("SELECT EXISTS(SELECT 1 FROM chats WHERE chat_id = :chatId)")
                .param("chatId", chatId)
                .query((rs, _) -> rs.getBoolean(1))
                .single();
    }

    @Override
    public Optional<ChatDTO> deleteByChatId(long chatId) {
        return jdbcClient
                .sql("DELETE FROM chats WHERE chat_id = :chatId RETURNING chat_id")
                .param("chatId", chatId)
                .query((rs, _) -> new ChatDTO(rs.getLong("chat_id")))
                .optional();
    }
}
