package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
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

    public SubscriptionDTO findTracked(long chatId, String url)
            throws ChatNotFoundException, LinkNotTrackedException {
        requireChat(chatId);
        return subscriptionRepository.findByChatIdAndUrl(chatId, url)
                .orElseThrow(() -> new LinkNotTrackedException(chatId, url));
    }

    public List<SubscriptionDTO> findAllTracked(long chatId) throws ChatNotFoundException {
        requireChat(chatId);
        return subscriptionRepository.findAllByChatId(chatId);
    }

    @Transactional
    public SubscriptionDTO track(long chatId, String url, List<String> tags, List<String> filters)
            throws LinkAlreadyTrackedException, ChatNotFoundException {
        requireChat(chatId);
        if (subscriptionRepository.existsByChatIdAndUrl(chatId, url)) {
            throw new LinkAlreadyTrackedException(chatId, url);
        }
        linkRepository.save(url);
        return subscriptionRepository.save(chatId, url, tags, filters);
    }

    @Transactional
    public SubscriptionDTO untrack(long chatId, String url)
            throws LinkNotTrackedException, ChatNotFoundException {
        requireChat(chatId);
        SubscriptionDTO subscription = subscriptionRepository.findByChatIdAndUrl(chatId, url)
                .orElseThrow(() -> new LinkNotTrackedException(chatId, url));
        subscriptionRepository.deleteByChatIdAndUrl(chatId, url);
        return subscription;
    }

    public Set<String> findTrackedUrls() {
        return linkRepository.findAll().stream()
                .map(LinkDTO::url)
                .collect(Collectors.toSet());
    }

    public Map<String, List<SubscriptionDTO>> findSubscriptionsByUrl() {
        return linkRepository.findAll().stream()
                .collect(Collectors.toMap(
                        LinkDTO::url,
                        link -> subscriptionRepository.findAllByUrl(link.url())));
    }

    public Optional<Instant> getUrlLastChecked(String url) {
        return linkRepository.findByUrl(url).map(LinkDTO::lastCheckedAt);
    }

    public boolean updateUrl(String url, Instant time) {
        Optional<LinkDTO> link = linkRepository.findByUrl(url);
        if (link.isEmpty() || time == null) {
            return false;
        }
        Instant lastChecked = link.orElseThrow().lastCheckedAt();
        if (lastChecked == null || time.isAfter(lastChecked)) {
            linkRepository.updateLastCheckedAt(url, time);
            return true;
        }
        return false;
    }

    private void requireChat(long chatId) throws ChatNotFoundException {
        if (!chatRepository.existsByChatId(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }
}