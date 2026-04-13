package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.SubscriptionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JpaSubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {
    Optional<SubscriptionEntity> findByChatIdAndLinkUrl(long chatId, String url);

    List<SubscriptionEntity> findAllByChatId(long chatId);

    List<SubscriptionEntity> findAllByLinkUrl(String url);

    boolean existsByChatIdAndLinkUrl(long chatId, String url);

    @Query("SELECT s.chat.id FROM SubscriptionEntity s WHERE s.link.url = :url")
    List<Long> findChatIdsByLinkUrl(String url);

    @Query("SELECT s FROM SubscriptionEntity s WHERE s.chat.id = :chatId AND :tag MEMBER OF s.tags")
    List<SubscriptionEntity> findAllByChatIdAndTagsContaining(long chatId, String tag);
}
