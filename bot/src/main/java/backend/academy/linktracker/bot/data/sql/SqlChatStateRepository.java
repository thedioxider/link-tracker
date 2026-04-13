package backend.academy.linktracker.bot.data.sql;

import backend.academy.linktracker.bot.commands.states.ChatState;
import backend.academy.linktracker.bot.commands.states.DefaultState;
import backend.academy.linktracker.bot.data.ChatStateRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "SQL")
@RequiredArgsConstructor
public class SqlChatStateRepository implements ChatStateRepository {
    private final JdbcClient jdbcClient;
    private final ObjectMapper objectMapper;

    @Override
    public void save(long chatId, ChatState state) {
        String json = serialize(state);
        jdbcClient
                .sql("""
                    INSERT INTO chat_states (chat_id, data) VALUES (:chatId, CAST(:data AS JSONB))
                    ON CONFLICT (chat_id) DO UPDATE SET data = CAST(:data AS JSONB)
                    """)
                .param("chatId", chatId)
                .param("data", json)
                .update();
    }

    @Override
    public Optional<ChatState> findByChatId(long chatId) {
        return jdbcClient
                .sql("SELECT data FROM chat_states WHERE chat_id = :chatId")
                .param("chatId", chatId)
                .query((rs, _) -> deserialize(rs.getString("data")))
                .optional();
    }

    @Override
    public void deleteByChatId(long chatId) {
        jdbcClient.sql("DELETE FROM chat_states WHERE chat_id = :chatId").param("chatId", chatId).update();
    }

    private String serialize(ChatState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize ChatState", e);
        }
    }

    private ChatState deserialize(String json) {
        try {
            return objectMapper.readValue(json, ChatState.class);
        } catch (JsonProcessingException e) {
            log.atWarn().addKeyValue("json", json).log("Failed to deserialize ChatState, falling back to default");
            return new DefaultState();
        }
    }
}
