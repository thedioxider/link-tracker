package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.Link;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class InMemoryRepository implements ChatRepository, LinkRepository {
    private final Map<Long, Map<String, Link>> chats = new ConcurrentHashMap<>();
    private final Map<String, Instant> urlLastUpdated = new ConcurrentHashMap<>();
    private final AtomicLong linkIdGenerator = new AtomicLong(0);

    @Override
    public boolean exists(long chatId) {
        return chats.containsKey(chatId);
    }

    @Override
    public void register(long chatId) throws ChatAlreadyExistsException {
        if (chats.putIfAbsent(chatId, new ConcurrentHashMap<>()) != null) {
            throw new ChatAlreadyExistsException(chatId);
        }
    }

    @Override
    public void delete(long chatId) throws ChatNotFoundException {
        if (chats.remove(chatId) == null) {
            throw new ChatNotFoundException(chatId);
        }
    }

    protected Map<String, Link> getTrackedMap(long chatId) throws ChatNotFoundException {
        Map<String, Link> trackedLinks = chats.get(chatId);
        if (trackedLinks == null) {
            throw new ChatNotFoundException(chatId);
        }
        return trackedLinks;
    }

    protected Optional<Link> getTrackedOptional(long chatId, String url) throws ChatNotFoundException {
        Map<String, Link> trackedLinks = getTrackedMap(chatId);
        return Optional.ofNullable(trackedLinks.get(url));
    }

    @Override
    public boolean checkIfTracked(long chatId, String url) throws ChatNotFoundException {
        return getTrackedOptional(chatId, url).isPresent();
    }

    @Override
    public Link findTracked(long chatId, String url) throws ChatNotFoundException, LinkNotTrackedException {
        Optional<Link> link = getTrackedOptional(chatId, url);
        if (link.isEmpty()) {
            throw new LinkNotTrackedException(chatId, url);
        }
        return link.orElseThrow();
    }

    @Override
    public List<Link> findAllTracked(long chatId) throws ChatNotFoundException {
        return getTrackedMap(chatId).values().stream().toList();
    }

    @Override
    public Link track(long chatId, String url, List<String> tags, List<String> filters)
            throws LinkAlreadyTrackedException, ChatNotFoundException {
        Map<String, Link> trackedLinks = getTrackedMap(chatId);
        Link link = new Link(linkIdGenerator.getAndIncrement(), url, tags, filters);
        if (trackedLinks.putIfAbsent(url, link) != null) {
            throw new LinkAlreadyTrackedException(chatId, url);
        }
        return link;
    }

    @Override
    public Link untrack(long chatId, String url) throws LinkNotTrackedException, ChatNotFoundException {
        Map<String, Link> trackedLinks = getTrackedMap(chatId);
        Link untrackedLink = trackedLinks.remove(url);
        if (untrackedLink == null) {
            throw new LinkNotTrackedException(chatId, url);
        }
        return untrackedLink;
    }

    @Override
    public Set<String> findTrackedUrls() {
        return chats.entrySet().stream()
                .flatMap(e -> e.getValue().keySet().stream())
                .collect(Collectors.toSet());
    }

    @Override
    public Map<String, Map<Long, Link>> findLinksByUrls() {
        Map<String, Map<Long, Link>> result = new HashMap<>();
        chats.forEach((chatId, links) -> links.forEach(
                (url, link) -> result.computeIfAbsent(url, _ -> new HashMap<>()).put(chatId, link)));
        return result;
    }

    @Override
    public Optional<Instant> getUrlLastChecked(String url) {
        return Optional.ofNullable(urlLastUpdated.get(url));
    }

    @Override
    public boolean updateUrl(String url, Instant updateTime) {
        Optional<Instant> lastUpdated = getUrlLastChecked(url);
        if (updateTime == null) return false;
        if (lastUpdated.isEmpty()) {
            urlLastUpdated.put(url, updateTime);
            return false;
        }
        if (updateTime.isAfter(lastUpdated.orElseThrow())) {
            urlLastUpdated.put(url, updateTime);
            return true;
        }
        return false;
    }
}
