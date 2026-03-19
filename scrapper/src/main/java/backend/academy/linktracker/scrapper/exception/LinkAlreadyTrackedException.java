package backend.academy.linktracker.scrapper.exception;

public final class LinkAlreadyTrackedException extends LinkException {
    public LinkAlreadyTrackedException(long chatId, String url) {
        super(chatId, url, "Link is already tracked for this chat");
    }
}
