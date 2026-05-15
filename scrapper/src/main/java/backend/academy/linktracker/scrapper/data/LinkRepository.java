package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.LinkState;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface LinkRepository {
    LinkDTO save(String url);

    Optional<LinkDTO> findByUrl(String url);

    Optional<LinkDTO> deleteByUrl(String url);

    Slice<LinkDTO> findBatch(Pageable pageable);

    List<String> findAllUrls();

    void updateLinkState(String url, Instant lastCheckedAt, @Nullable LinkState state);
}
