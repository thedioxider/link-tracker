package backend.academy.linktracker.scrapper.exception;

public final class LinkNotTrackedException extends LinkException {
    public LinkNotTrackedException(long chatId, String url) {
        super(chatId, url, "Link is not tracked for this chat");
    }
}
