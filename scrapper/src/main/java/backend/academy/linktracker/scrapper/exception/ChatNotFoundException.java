package backend.academy.linktracker.scrapper.exception;

public class ChatNotFoundException extends ChatException {
    public ChatNotFoundException(long chatId) {
        super(chatId, "Chat not found");
    }
}
