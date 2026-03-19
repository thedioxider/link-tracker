package backend.academy.linktracker.scrapper.exception;

import java.net.URI;

public class LinkAlreadyTrackedException extends LinkException {
    public LinkAlreadyTrackedException(long chatId, URI url) {
        super(chatId, url, "Link is already tracked for this chat");
    }
}
