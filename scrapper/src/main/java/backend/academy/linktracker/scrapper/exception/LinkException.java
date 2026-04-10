package backend.academy.linktracker.scrapper.exception;

import lombok.Getter;

public abstract sealed class LinkException extends RuntimeException
        permits LinkAlreadyTrackedException, LinkNotTrackedException {
    @Getter
    private final String url;

    @Getter
    private final long chatId;

    public LinkException(long chatId, String url, String message) {
        super(message);
        this.chatId = chatId;
        this.url = url;
    }
}
