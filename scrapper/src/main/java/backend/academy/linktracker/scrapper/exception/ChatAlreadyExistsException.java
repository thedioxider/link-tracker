package backend.academy.linktracker.scrapper.exception;

public final class ChatAlreadyExistsException extends ChatException {
    public ChatAlreadyExistsException(long chatId) {
        super(chatId, "Chat already exists");
    }
}
