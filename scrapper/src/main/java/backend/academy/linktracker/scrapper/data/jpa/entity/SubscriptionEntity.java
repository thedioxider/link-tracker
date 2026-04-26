package backend.academy.linktracker.scrapper.data.jpa.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

@Entity
@Table(name = "subscriptions", uniqueConstraints = @UniqueConstraint(columnNames = {"chat_id", "link_id"}))
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    private ChatEntity chat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "link_id", nullable = false)
    private LinkEntity link;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "subscription_tags", joinColumns = @JoinColumn(name = "subscription_id"))
    @Column(name = "name", nullable = false)
    @Fetch(FetchMode.SUBSELECT)
    private List<String> tags = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "subscription_filters", joinColumns = @JoinColumn(name = "subscription_id"))
    @Column(name = "name", nullable = false)
    @Fetch(FetchMode.SUBSELECT)
    private List<String> filters = new ArrayList<>();

    public SubscriptionEntity(ChatEntity chat, LinkEntity link, List<String> tags, List<String> filters) {
        this.chat = chat;
        this.link = link;
        this.tags = new ArrayList<>(tags);
        this.filters = new ArrayList<>(filters);
    }
}
