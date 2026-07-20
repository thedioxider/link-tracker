package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.LinkState;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkService {
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;

    public boolean checkIfTracked(long chatId, String url) throws ChatNotFoundException {
        requireChat(chatId);
        return subscriptionRepository.existsByChatIdAndUrl(chatId, url);
    }

    public SubscriptionDTO findTracked(long chatId, String url) throws ChatNotFoundException, LinkNotTrackedException {
        requireChat(chatId);
        return subscriptionRepository
                .findByChatIdAndUrl(chatId, url)
                .orElseThrow(() -> new LinkNotTrackedException(chatId, url));
    }

    @Cacheable(value = "links", key = "#chatId")
    public List<SubscriptionDTO> findAllTracked(long chatId) throws ChatNotFoundException {
        requireChat(chatId);
        return subscriptionRepository.findAllByChatId(chatId);
    }

    public List<SubscriptionDTO> findAllTrackedByTag(long chatId, String tag) throws ChatNotFoundException {
        requireChat(chatId);
        return subscriptionRepository.findAllByChatIdAndTag(chatId, tag);
    }

    @CacheEvict(value = "links", key = "#chatId")
    public void addTag(long chatId, String url, String tag) throws ChatNotFoundException {
        requireChat(chatId);
        subscriptionRepository.addTag(chatId, url, tag);
    }

    @CacheEvict(value = "links", key = "#chatId")
    public void removeTag(long chatId, String url, String tag) throws ChatNotFoundException {
        requireChat(chatId);
        subscriptionRepository.removeTag(chatId, url, tag);
    }

    @CacheEvict(value = "links", key = "#chatId")
    @Transactional
    public SubscriptionDTO track(long chatId, String url, List<String> tags, List<String> filters)
            throws LinkAlreadyTrackedException, ChatNotFoundException {
        requireChat(chatId);
        linkRepository.save(url);
        return subscriptionRepository
                .save(chatId, url, tags, filters)
                .orElseThrow(() -> new LinkAlreadyTrackedException(chatId, url));
    }

    @CacheEvict(value = "links", key = "#chatId")
    @Transactional
    public SubscriptionDTO untrack(long chatId, String url) throws LinkNotTrackedException, ChatNotFoundException {
        requireChat(chatId);
        return subscriptionRepository
                .deleteByChatIdAndUrl(chatId, url)
                .orElseThrow(() -> new LinkNotTrackedException(chatId, url));
    }

    public Slice<LinkDTO> findTrackedLinksBatch(Pageable pageable) {
        return linkRepository.findBatch(pageable);
    }

    public Set<String> findTrackedUrls() {
        return Set.copyOf(linkRepository.findAllUrls());
    }

    public List<Long> findSubscriberChatIds(String url) {
        return subscriptionRepository.findChatIdsByUrl(url);
    }

    public Optional<Instant> getUrlLastChecked(String url) {
        return linkRepository.findByUrl(url).map(LinkDTO::lastCheckedAt);
    }

    public void updateLinkState(String url, Instant lastCheckedAt, @Nullable LinkState state) {
        linkRepository.updateLinkState(url, lastCheckedAt, state);
    }

    private void requireChat(long chatId) throws ChatNotFoundException {
        if (!chatRepository.existsByChatId(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }
}
