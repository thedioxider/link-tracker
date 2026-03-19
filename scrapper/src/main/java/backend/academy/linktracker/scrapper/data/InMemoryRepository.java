package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.Link;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class InMemoryRepository implements ChatRepository, LinkRepository {
    private final Map<Long, Set<Link>> chats = new ConcurrentHashMap<>();
    private final AtomicLong linkIdGenerator = new AtomicLong(0);

    @Override
    public void register(long chatId) throws ChatAlreadyExistsException {
        if (chats.putIfAbsent(chatId, ConcurrentHashMap.newKeySet()) != null) {
            throw new ChatAlreadyExistsException(chatId);
        }
    }

    @Override
    public void delete(long chatId) throws ChatNotFoundException {
        if (chats.remove(chatId) == null) {
            throw new ChatNotFoundException(chatId);
        }
    }

    @Override
    public boolean exists(long chatId) {
        return chats.containsKey(chatId);
    }

    protected Set<Link> getTrackedSet(long chatId) throws ChatNotFoundException {
        Set<Link> trackedLinks = chats.get(chatId);
        if (trackedLinks == null) {
            throw new ChatNotFoundException(chatId);
        }
        return trackedLinks;
    }

    protected Optional<Link> getTrackedOptional(long chatId, URI url) throws ChatNotFoundException {
        Set<Link> trackedLinks = getTrackedSet(chatId);
        return trackedLinks.stream()
                .filter(link -> link.url().normalize().equals(url.normalize()))
                .findAny();
    }

    @Override
    public boolean checkIfTracked(long chatId, URI url) throws ChatNotFoundException {
        return getTrackedOptional(chatId, url).isPresent();
    }

    @Override
    public Link findTracked(long chatId, URI url) throws ChatNotFoundException, LinkNotTrackedException {
        Optional<Link> link = getTrackedOptional(chatId, url);
        if (link.isEmpty()) {
            throw new LinkNotTrackedException(chatId, url);
        }
        return link.get();
    }

    @Override
    public List<Link> findAllTracked(long chatId) throws ChatNotFoundException {
        return getTrackedSet(chatId).stream().toList();
    }

    @Override
    public Link track(long chatId, URI url, List<String> tags, List<String> filters)
            throws LinkAlreadyTrackedException, ChatNotFoundException {
        if (checkIfTracked(chatId, url)) {
            throw new LinkAlreadyTrackedException(chatId, url);
        }
        Set<Link> trackedLinks = getTrackedSet(chatId);
        Link link = new Link(linkIdGenerator.getAndIncrement(), url.normalize(), tags, filters);
        trackedLinks.add(link);
        return link;
    }

    @Override
    public Link untrack(long chatId, URI url) throws LinkNotTrackedException, ChatNotFoundException {
        Set<Link> trackedLinks = getTrackedSet(chatId);
        Link untrackedLink = findTracked(chatId, url);
        if (!trackedLinks.remove(untrackedLink)) {
            throw new LinkNotTrackedException(chatId, url);
        }
        return untrackedLink;
    }
}
