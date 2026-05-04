package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {
    Optional<SubscriptionDTO> save(long chatId, String url, List<String> tags, List<String> filters);

    Optional<SubscriptionDTO> deleteByChatIdAndUrl(long chatId, String url);

    Optional<SubscriptionDTO> findByChatIdAndUrl(long chatId, String url);

    List<SubscriptionDTO> findAllByChatId(long chatId);

    List<SubscriptionDTO> findAllByUrl(String url);

    List<Long> findChatIdsByUrl(String url);

    boolean existsByChatIdAndUrl(long chatId, String url);

    List<SubscriptionDTO> findAllByChatIdAndTag(long chatId, String tag);

    void addTag(long chatId, String url, String tag);

    void removeTag(long chatId, String url, String tag);
}
