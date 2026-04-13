package backend.academy.linktracker.bot.data.jpa;

import backend.academy.linktracker.bot.commands.states.ChatState;
import backend.academy.linktracker.bot.data.ChatStateRepository;
import backend.academy.linktracker.bot.commands.states.DefaultState;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmChatStateRepository implements ChatStateRepository {
    private final JpaChatStateRepository jpa;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void save(long chatId, ChatState state) {
        String json = serialize(state);
        jpa.findById(chatId).ifPresentOrElse(
                entity -> entity.setData(json),
                () -> jpa.save(new ChatStateEntity(chatId, json)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChatState> findByChatId(long chatId) {
        return jpa.findById(chatId).map(entity -> deserialize(entity.getData()));
    }

    @Override
    @Transactional
    public void deleteByChatId(long chatId) {
        jpa.deleteById(chatId);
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
