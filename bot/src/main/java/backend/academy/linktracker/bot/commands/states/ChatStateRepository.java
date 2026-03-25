package backend.academy.linktracker.bot.commands.states;

public interface ChatStateRepository {
    ChatStateHandler getChatState(long id);

    void setChatState(long id, ChatStateHandler stateHandler);

    void clearChatState(long id);
}
