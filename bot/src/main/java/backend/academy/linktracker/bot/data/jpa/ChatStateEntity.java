package backend.academy.linktracker.bot.data.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "chat_states")
@Getter
@Setter
@NoArgsConstructor
public class ChatStateEntity {
    @Id
    @Column(name = "chat_id")
    private Long chatId;

    @Column(name = "data", nullable = false, columnDefinition = "jsonb")
    private String data;

    public ChatStateEntity(long chatId, String data) {
        this.chatId = chatId;
        this.data = data;
    }
}
