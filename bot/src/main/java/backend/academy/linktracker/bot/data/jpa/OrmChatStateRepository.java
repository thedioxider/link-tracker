package backend.academy.linktracker.bot.data.jpa;

import backend.academy.linktracker.bot.commands.states.ChatState;
import backend.academy.linktracker.bot.commands.states.ChatStateJsonMapper;
import backend.academy.linktracker.bot.data.ChatStateRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmChatStateRepository implements ChatStateRepository {
    private final JpaChatStateRepository jpa;
    private final ChatStateJsonMapper stateMapper;

    @Override
    @Transactional
    public void save(long chatId, ChatState state) {
        String json = stateMapper.serialize(state);
        jpa.findById(chatId)
                .ifPresentOrElse(entity -> entity.setData(json), () -> jpa.save(new ChatStateEntity(chatId, json)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChatState> findByChatId(long chatId) {
        return jpa.findById(chatId).map(entity -> stateMapper.deserialize(entity.getData()));
    }

    @Override
    @Transactional
    public void deleteByChatId(long chatId) {
        jpa.deleteById(chatId);
    }
}
