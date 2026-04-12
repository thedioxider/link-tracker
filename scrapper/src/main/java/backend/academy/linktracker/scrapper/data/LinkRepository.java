package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    LinkDTO save(String url);

    Optional<LinkDTO> findByUrl(String url);

    void deleteByUrl(String url);

    List<LinkDTO> findAll();

    void updateLastCheckedAt(String url, Instant time);
}