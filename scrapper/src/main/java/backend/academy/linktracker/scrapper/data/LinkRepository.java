package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.Link;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface LinkRepository {
    boolean checkIfTracked(long chatId, String url) throws ChatNotFoundException;

    Link findTracked(long chatId, String url) throws ChatNotFoundException, LinkNotTrackedException;

    List<Link> findAllTracked(long chatId) throws ChatNotFoundException;

    Link track(long chatId, String url, List<String> tags, List<String> filters)
            throws LinkAlreadyTrackedException, ChatNotFoundException;

    Link untrack(long chatId, String url) throws LinkNotTrackedException, ChatNotFoundException;

    Set<String> findTrackedUrls();

    Map<String, Map<Long, Link>> findLinksByUrls();

    Optional<Instant> getUrlLastChecked(String url);

    boolean updateUrl(String url, Instant time);
}
