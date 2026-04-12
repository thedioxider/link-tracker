package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.SubscriptionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {
    Optional<SubscriptionEntity> findByChatIdAndLinkUrl(long chatId, String url);

    List<SubscriptionEntity> findAllByChatId(long chatId);

    List<SubscriptionEntity> findAllByLinkUrl(String url);

    boolean existsByChatIdAndLinkUrl(long chatId, String url);
}
