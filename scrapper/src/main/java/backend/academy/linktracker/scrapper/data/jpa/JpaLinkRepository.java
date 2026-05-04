package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.LinkEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long> {
    Optional<LinkEntity> findByUrl(String url);

    @Query("SELECT l.url FROM LinkEntity l")
    List<String> findAllUrls();
}
