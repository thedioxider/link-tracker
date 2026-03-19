package backend.academy.linktracker.scrapper.exception;

import java.net.URI;

public class LinkNotTrackedException extends LinkException {
    public LinkNotTrackedException(long chatId, URI link) {
        super(chatId, link, "Link is not tracked for this chat");
    }
}
