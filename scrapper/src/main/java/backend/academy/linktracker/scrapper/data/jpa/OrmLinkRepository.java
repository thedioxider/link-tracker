package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.jpa.entity.LinkEntity;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.LinkState;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "ORM")
@RequiredArgsConstructor
public class OrmLinkRepository implements LinkRepository {
    private final JpaLinkRepository jpa;

    private static LinkDTO toDTO(LinkEntity e) {
        return new LinkDTO(e.getUrl(), e.getLastCheckedAt(), e.getState());
    }

    @Override
    @Transactional
    public LinkDTO save(String url) {
        return jpa.findByUrl(url).map(OrmLinkRepository::toDTO).orElseGet(() -> toDTO(jpa.save(new LinkEntity(url))));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LinkDTO> findByUrl(String url) {
        return jpa.findByUrl(url).map(OrmLinkRepository::toDTO);
    }

    @Override
    @Transactional
    public Optional<LinkDTO> deleteByUrl(String url) {
        return jpa.findByUrl(url).map(entity -> {
            jpa.delete(entity);
            return toDTO(entity);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Slice<LinkDTO> findBatch(Pageable pageable) {
        return jpa.findBatch(pageable).map(OrmLinkRepository::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findAllUrls() {
        return jpa.findAllUrls();
    }

    @Override
    @Transactional
    public void updateLinkState(String url, Instant lastCheckedAt, @Nullable LinkState state) {
        jpa.findByUrl(url).ifPresent(entity -> {
            entity.setLastCheckedAt(lastCheckedAt);
            entity.setState(state);
        });
    }
}
