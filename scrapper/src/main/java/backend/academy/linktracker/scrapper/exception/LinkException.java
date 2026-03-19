package backend.academy.linktracker.scrapper.exception;

import lombok.Getter;

public class LinkException extends RuntimeException {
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
