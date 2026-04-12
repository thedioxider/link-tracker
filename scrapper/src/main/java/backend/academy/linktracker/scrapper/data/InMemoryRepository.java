package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryRepository implements ChatRepository, LinkRepository, SubscriptionRepository {
    private final Map<Long, ChatDTO> chats = new ConcurrentHashMap<>();
    private final Map<String, LinkDTO> links = new ConcurrentHashMap<>();
    private final Map<String, SubscriptionDTO> subscriptions = new ConcurrentHashMap<>();

    private static String subscriptionKey(long chatId, String url) {
        return chatId + ":" + url;
    }

    // ChatRepository

    @Override
    public ChatDTO save(long chatId) {
        ChatDTO chat = new ChatDTO(chatId);
        chats.put(chatId, chat);
        return chat;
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
    public void deleteByChatId(long chatId) {
        chats.remove(chatId);
        subscriptions.entrySet().removeIf(e -> e.getValue().chat().chatId() == chatId);
    }

    // LinkRepository

    @Override
    public LinkDTO save(String url) {
        return links.computeIfAbsent(url, u -> new LinkDTO(u, null));
    }

    @Override
    public Optional<LinkDTO> findByUrl(String url) {
        return Optional.ofNullable(links.get(url));
    }

    @Override
    public void deleteByUrl(String url) {
        links.remove(url);
        subscriptions.entrySet().removeIf(e -> e.getValue().link().url().equals(url));
    }

    @Override
    public List<LinkDTO> findAll() {
        return List.copyOf(links.values());
    }

    @Override
    public void updateLastCheckedAt(String url, Instant time) {
        links.computeIfPresent(url, (u, link) -> new LinkDTO(u, time));
    }

    // SubscriptionRepository

    @Override
    public SubscriptionDTO save(long chatId, String url, List<String> tags, List<String> filters) {
        LinkDTO link = links.computeIfAbsent(url, u -> new LinkDTO(u, null));
        ChatDTO chat = chats.get(chatId);
        SubscriptionDTO subscription = new SubscriptionDTO(chat, link, List.copyOf(tags), List.copyOf(filters));
        subscriptions.put(subscriptionKey(chatId, url), subscription);
        return subscription;
    }

    @Override
    public void deleteByChatIdAndUrl(long chatId, String url) {
        subscriptions.remove(subscriptionKey(chatId, url));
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
    public boolean existsByChatIdAndUrl(long chatId, String url) {
        return subscriptions.containsKey(subscriptionKey(chatId, url));
    }
}
