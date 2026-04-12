package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.LinkEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long> {
    Optional<LinkEntity> findByUrl(String url);
}
