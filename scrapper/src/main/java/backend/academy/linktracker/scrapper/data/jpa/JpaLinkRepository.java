package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.LinkEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long> {
    Optional<LinkEntity> findByUrl(String url);

    @Query("SELECT l.url FROM LinkEntity l")
    List<String> findAllUrls();

    @Query("SELECT l FROM LinkEntity l ORDER BY l.lastCheckedAt ASC NULLS FIRST")
    Slice<LinkEntity> findBatch(Pageable pageable);
}
