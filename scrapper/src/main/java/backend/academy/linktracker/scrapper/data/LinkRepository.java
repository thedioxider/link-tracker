package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    LinkDTO save(String url);

    Optional<LinkDTO> findByUrl(String url);

    Optional<LinkDTO> deleteByUrl(String url);

    List<LinkDTO> findAll();

    List<String> findAllUrls();

    boolean updateLastCheckedIfNewer(String url, Instant time);
}
