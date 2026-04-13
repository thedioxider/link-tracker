package backend.academy.linktracker.bot.commands.states;

import java.util.Optional;

public interface ChatStateRepository {
    void save(long chatId, ChatState state);

    Optional<ChatState> findByChatId(long chatId);

    void deleteByChatId(long chatId);
}
