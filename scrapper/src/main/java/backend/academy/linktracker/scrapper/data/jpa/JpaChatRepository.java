package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaChatRepository extends JpaRepository<ChatEntity, Long> {
}
