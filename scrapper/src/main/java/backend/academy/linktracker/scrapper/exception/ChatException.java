package backend.academy.linktracker.scrapper.exception;

import lombok.Getter;

public abstract sealed class ChatException extends RuntimeException
        permits ChatAlreadyExistsException, ChatNotFoundException {
    @Getter
    private final long chatId;

    public ChatException(long chatId, String message) {
        super(message);
        this.chatId = chatId;
    }
}
