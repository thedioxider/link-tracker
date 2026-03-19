package backend.academy.linktracker.scrapper.exception;

import lombok.Getter;

public class ChatException extends RuntimeException {
    @Getter
    private final long chatId;

    public ChatException(long chatId, String message) {
        super(message);
        this.chatId = chatId;
    }
}
