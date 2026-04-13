package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.jpa.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface JpaChatRepository extends JpaRepository<ChatEntity, Long> {
    @Modifying
    @Query(value = "INSERT INTO chats (chat_id) VALUES (:chatId) ON CONFLICT DO NOTHING", nativeQuery = true)
    int insertIfAbsent(long chatId);
}
