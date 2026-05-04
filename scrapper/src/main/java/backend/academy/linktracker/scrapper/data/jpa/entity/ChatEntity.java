package backend.academy.linktracker.scrapper.data.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "chats")
@Getter
@Setter
@NoArgsConstructor
public class ChatEntity implements Persistable<Long> {
    @Id
    @Column(name = "chat_id")
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false, insertable = false)
    private Instant createdAt;

    @Transient
    private boolean isNew;

    public ChatEntity(long id) {
        this.id = id;
        this.isNew = true;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}
