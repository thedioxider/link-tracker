package backend.academy.linktracker.scrapper.data.jpa.entity;

import backend.academy.linktracker.scrapper.data.jpa.LinkStateConverter;
import backend.academy.linktracker.scrapper.data.model.LinkState;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "links")
@Getter
@Setter
@NoArgsConstructor
public class LinkEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String url;

    @Nullable
    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Nullable
    @Column(name = "state", columnDefinition = "jsonb")
    @Convert(converter = LinkStateConverter.class)
    @JdbcTypeCode(SqlTypes.JSON)
    private LinkState state;

    public LinkEntity(String url) {
        this.url = url;
    }
}
