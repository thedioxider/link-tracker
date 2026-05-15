package backend.academy.linktracker.scrapper.data.sql;

import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.jpa.LinkStateConverter;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.LinkState;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "SQL")
public class SqlLinkRepository implements LinkRepository {
    private final JdbcClient jdbcClient;
    private final LinkStateConverter stateConverter;
    private final RowMapper<LinkDTO> linkMapper;

    public SqlLinkRepository(JdbcClient jdbcClient, LinkStateConverter stateConverter) {
        this.jdbcClient = jdbcClient;
        this.stateConverter = stateConverter;
        this.linkMapper = (rs, _) -> {
            OffsetDateTime lastChecked = rs.getObject("last_checked_at", OffsetDateTime.class);
            Instant lastCheckedAt = lastChecked != null ? lastChecked.toInstant() : null;
            return new LinkDTO(
                    rs.getString("url"), lastCheckedAt, stateConverter.convertToEntityAttribute(rs.getString("state")));
        };
    }

    @Override
    public LinkDTO save(String url) {
        return jdbcClient
                .sql("INSERT INTO links (url) VALUES (:url) ON CONFLICT (url) DO NOTHING"
                        + " RETURNING url, last_checked_at, state")
                .param("url", url)
                .query(linkMapper)
                .optional()
                .orElseGet(() -> findByUrl(url).orElseThrow());
    }

    @Override
    public Optional<LinkDTO> findByUrl(String url) {
        return jdbcClient
                .sql("SELECT url, last_checked_at, state FROM links WHERE url = :url")
                .param("url", url)
                .query(linkMapper)
                .optional();
    }

    @Override
    public Optional<LinkDTO> deleteByUrl(String url) {
        return jdbcClient
                .sql("DELETE FROM links WHERE url = :url RETURNING url, last_checked_at, state")
                .param("url", url)
                .query(linkMapper)
                .optional();
    }

    @Override
    public Slice<LinkDTO> findBatch(Pageable pageable) {
        int limit = pageable.getPageSize();
        List<LinkDTO> results = jdbcClient
                .sql("SELECT url, last_checked_at, state FROM links"
                        + " ORDER BY last_checked_at ASC NULLS FIRST"
                        + " LIMIT :limit OFFSET :offset")
                .param("limit", limit + 1)
                .param("offset", pageable.getOffset())
                .query(linkMapper)
                .list();
        boolean hasNext = results.size() > limit;
        return new SliceImpl<>(hasNext ? results.subList(0, limit) : results, pageable, hasNext);
    }

    @Override
    public List<String> findAllUrls() {
        return jdbcClient
                .sql("SELECT url FROM links")
                .query((rs, _) -> rs.getString("url"))
                .list();
    }

    @Override
    public void updateLinkState(String url, Instant lastCheckedAt, @Nullable LinkState state) {
        jdbcClient
                .sql("UPDATE links SET last_checked_at = :time, state = :state::jsonb WHERE url = :url")
                .param("time", OffsetDateTime.ofInstant(lastCheckedAt, ZoneOffset.UTC))
                .param("state", stateConverter.convertToDatabaseColumn(state))
                .param("url", url)
                .update();
    }
}
