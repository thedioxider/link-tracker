package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.LinkState;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

@Deprecated
@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "INMEMORY")
public class InMemoryRepository implements ChatRepository, LinkRepository, SubscriptionRepository {
    private final Map<Long, ChatDTO> chats = new ConcurrentHashMap<>();
    private final Map<String, LinkDTO> links = new ConcurrentHashMap<>();
    private final Map<String, SubscriptionDTO> subscriptions = new ConcurrentHashMap<>();

    private static String subscriptionKey(long chatId, String url) {
        return chatId + ":" + url;
    }

    // ChatRepository

    @Override
    public Optional<ChatDTO> save(long chatId) {
        ChatDTO chat = new ChatDTO(chatId);
        if (chats.putIfAbsent(chatId, chat) != null) {
            return Optional.empty();
        }
        return Optional.of(chat);
    }

    @Override
    public Optional<ChatDTO> findByChatId(long chatId) {
        return Optional.ofNullable(chats.get(chatId));
    }

    @Override
    public boolean existsByChatId(long chatId) {
        return chats.containsKey(chatId);
    }

    @Override
    public Optional<ChatDTO> deleteByChatId(long chatId) {
        ChatDTO removed = chats.remove(chatId);
        if (removed != null) {
            subscriptions.entrySet().removeIf(e -> e.getValue().chat().chatId() == chatId);
        }
        return Optional.ofNullable(removed);
    }

    // LinkRepository

    @Override
    public LinkDTO save(String url) {
        return links.computeIfAbsent(url, u -> new LinkDTO(u, null, null));
    }

    @Override
    public Optional<LinkDTO> findByUrl(String url) {
        return Optional.ofNullable(links.get(url));
    }

    @Override
    public Optional<LinkDTO> deleteByUrl(String url) {
        LinkDTO removed = links.remove(url);
        if (removed != null) {
            subscriptions.entrySet().removeIf(e -> e.getValue().link().url().equals(url));
        }
        return Optional.ofNullable(removed);
    }

    @Override
    public Slice<LinkDTO> findBatch(Pageable pageable) {
        int size = pageable.getPageSize();
        List<LinkDTO> content = links.values().stream()
                .skip(pageable.getOffset())
                .limit(size + 1L)
                .toList();
        return new SliceImpl<>(
                content.size() > size ? content.subList(0, size) : content, pageable, content.size() > size);
    }

    @Override
    public List<String> findAllUrls() {
        return List.copyOf(links.keySet());
    }

    @Override
    public void updateLinkState(String url, Instant lastCheckedAt, LinkState state) {
        links.computeIfPresent(url, (u, link) -> new LinkDTO(u, lastCheckedAt, state));
    }

    // SubscriptionRepository

    @Override
    public Optional<SubscriptionDTO> save(long chatId, String url, List<String> tags, List<String> filters) {
        String key = subscriptionKey(chatId, url);
        if (subscriptions.containsKey(key)) {
            return Optional.empty();
        }
        ChatDTO chat = chats.get(chatId);
        if (chat == null) {
            return Optional.empty();
        }
        LinkDTO link = links.computeIfAbsent(url, u -> new LinkDTO(u, null, null));
        SubscriptionDTO subscription = new SubscriptionDTO(chat, link, List.copyOf(tags), List.copyOf(filters));
        subscriptions.put(key, subscription);
        return Optional.of(subscription);
    }

    @Override
    public Optional<SubscriptionDTO> deleteByChatIdAndUrl(long chatId, String url) {
        return Optional.ofNullable(subscriptions.remove(subscriptionKey(chatId, url)));
    }

    @Override
    public Optional<SubscriptionDTO> findByChatIdAndUrl(long chatId, String url) {
        return Optional.ofNullable(subscriptions.get(subscriptionKey(chatId, url)));
    }

    @Override
    public List<SubscriptionDTO> findAllByChatId(long chatId) {
        return subscriptions.values().stream()
                .filter(s -> s.chat().chatId() == chatId)
                .toList();
    }

    @Override
    public List<SubscriptionDTO> findAllByUrl(String url) {
        return subscriptions.values().stream()
                .filter(s -> s.link().url().equals(url))
                .toList();
    }

    @Override
    public List<Long> findChatIdsByUrl(String url) {
        return subscriptions.values().stream()
                .filter(s -> s.link().url().equals(url))
                .map(s -> s.chat().chatId())
                .toList();
    }

    @Override
    public boolean existsByChatIdAndUrl(long chatId, String url) {
        return subscriptions.containsKey(subscriptionKey(chatId, url));
    }

    @Override
    public List<SubscriptionDTO> findAllByChatIdAndTag(long chatId, String tag) {
        return subscriptions.values().stream()
                .filter(s -> s.chat().chatId() == chatId && s.tags().contains(tag))
                .toList();
    }

    @Override
    public void addTag(long chatId, String url, String tag) {
        String key = subscriptionKey(chatId, url);
        SubscriptionDTO sub = subscriptions.get(key);
        if (sub != null && !sub.tags().contains(tag)) {
            var tags = new ArrayList<>(sub.tags());
            tags.add(tag);
            subscriptions.put(key, new SubscriptionDTO(sub.chat(), sub.link(), List.copyOf(tags), sub.filters()));
        }
    }

    @Override
    public void removeTag(long chatId, String url, String tag) {
        String key = subscriptionKey(chatId, url);
        SubscriptionDTO sub = subscriptions.get(key);
        if (sub != null) {
            var tags = new ArrayList<>(sub.tags());
            tags.remove(tag);
            subscriptions.put(key, new SubscriptionDTO(sub.chat(), sub.link(), List.copyOf(tags), sub.filters()));
        }
    }
}
