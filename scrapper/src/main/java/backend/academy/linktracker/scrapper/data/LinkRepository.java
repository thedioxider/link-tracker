package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.Link;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.net.URI;
import java.util.List;

public interface LinkRepository {
    Link track(long chatId, URI link, List<String> tags, List<String> filters)
            throws LinkAlreadyTrackedException, ChatNotFoundException;

    Link untrack(long chatId, URI link) throws LinkNotTrackedException, ChatNotFoundException;

    List<Link> findAllTracked(long chatId) throws ChatNotFoundException;
}
