package backend.academy.linktracker.scrapper.exception;

import java.net.URI;
import lombok.Getter;

public class LinkException extends RuntimeException {
    @Getter
    private final URI url;

    @Getter
    private final long chatId;

    public LinkException(long chatId, URI url, String message) {
        super(message);
        this.chatId = chatId;
        this.url = url;
    }
}
