package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.SubscriptionRepository;
import backend.academy.linktracker.scrapper.data.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.data.jpa.entity.LinkEntity;
import backend.academy.linktracker.scrapper.data.jpa.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmSubscriptionRepository implements SubscriptionRepository {
    private final JpaSubscriptionRepository jpa;
    private final JpaChatRepository chatJpa;
    private final JpaLinkRepository linkJpa;

    private static SubscriptionDTO toDTO(SubscriptionEntity e) {
        return new SubscriptionDTO(
                new ChatDTO(e.getChat().getId()),
                new LinkDTO(
                        e.getLink().getUrl(),
                        e.getLink().getLastCheckedAt(),
                        e.getLink().getState()),
                List.copyOf(e.getTags()),
                List.copyOf(e.getFilters()));
    }

    @Override
    @Transactional
    public Optional<SubscriptionDTO> save(long chatId, String url, List<String> tags, List<String> filters) {
        Optional<LinkEntity> link = linkJpa.findByUrl(url);
        if (link.isEmpty() || jpa.existsByChatIdAndLinkUrl(chatId, url)) {
            return Optional.empty();
        }
        ChatEntity chat = chatJpa.getReferenceById(chatId);
        SubscriptionEntity entity = new SubscriptionEntity(chat, link.orElseThrow(), tags, filters);
        return Optional.of(toDTO(jpa.save(entity)));
    }

    @Override
    @Transactional
    public Optional<SubscriptionDTO> deleteByChatIdAndUrl(long chatId, String url) {
        return jpa.findByChatIdAndLinkUrl(chatId, url).map(entity -> {
            SubscriptionDTO dto = toDTO(entity);
            jpa.delete(entity);
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SubscriptionDTO> findByChatIdAndUrl(long chatId, String url) {
        return jpa.findByChatIdAndLinkUrl(chatId, url).map(OrmSubscriptionRepository::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionDTO> findAllByChatId(long chatId) {
        return jpa.findAllByChatId(chatId).stream()
                .map(OrmSubscriptionRepository::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionDTO> findAllByUrl(String url) {
        return jpa.findAllByLinkUrl(url).stream()
                .map(OrmSubscriptionRepository::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> findChatIdsByUrl(String url) {
        return jpa.findChatIdsByLinkUrl(url);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByChatIdAndUrl(long chatId, String url) {
        return jpa.existsByChatIdAndLinkUrl(chatId, url);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionDTO> findAllByChatIdAndTag(long chatId, String tag) {
        return jpa.findAllByChatIdAndTagsContaining(chatId, tag).stream()
                .map(OrmSubscriptionRepository::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void addTag(long chatId, String url, String tag) {
        jpa.findByChatIdAndLinkUrl(chatId, url).ifPresent(entity -> {
            if (!entity.getTags().contains(tag)) {
                entity.getTags().add(tag);
            }
        });
    }

    @Override
    @Transactional
    public void removeTag(long chatId, String url, String tag) {
        jpa.findByChatIdAndLinkUrl(chatId, url)
                .ifPresent(entity -> entity.getTags().remove(tag));
    }
}
