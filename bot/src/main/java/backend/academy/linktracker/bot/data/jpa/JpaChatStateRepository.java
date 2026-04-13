package backend.academy.linktracker.bot.data.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaChatStateRepository extends JpaRepository<ChatStateEntity, Long> {
}
