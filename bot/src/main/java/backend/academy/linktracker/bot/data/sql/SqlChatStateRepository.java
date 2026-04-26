package backend.academy.linktracker.bot.data.sql;

import backend.academy.linktracker.bot.commands.states.ChatState;
import backend.academy.linktracker.bot.commands.states.ChatStateJsonMapper;
import backend.academy.linktracker.bot.data.ChatStateRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "SQL")
@RequiredArgsConstructor
public class SqlChatStateRepository implements ChatStateRepository {
    private final JdbcClient jdbcClient;
    private final ChatStateJsonMapper stateMapper;

    @Override
    public void save(long chatId, ChatState state) {
        String json = stateMapper.serialize(state);
        jdbcClient.sql("""
                    INSERT INTO chat_states (chat_id, data) VALUES (:chatId, CAST(:data AS JSONB))
                    ON CONFLICT (chat_id) DO UPDATE SET data = CAST(:data AS JSONB)
                    """).param("chatId", chatId).param("data", json).update();
    }

    @Override
    public Optional<ChatState> findByChatId(long chatId) {
        return jdbcClient
                .sql("SELECT data FROM chat_states WHERE chat_id = :chatId")
                .param("chatId", chatId)
                .query((rs, _) -> stateMapper.deserialize(rs.getString("data")))
                .optional();
    }

    @Override
    public void deleteByChatId(long chatId) {
        jdbcClient
                .sql("DELETE FROM chat_states WHERE chat_id = :chatId")
                .param("chatId", chatId)
                .update();
    }
}
