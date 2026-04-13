package backend.academy.linktracker.scrapper.data.sql;

import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "SQL")
@RequiredArgsConstructor
public class SqlLinkRepository implements LinkRepository {
    private final JdbcClient jdbcClient;

    private static final RowMapper<LinkDTO> LINK_MAPPER = (rs, _) -> {
        OffsetDateTime lastChecked = rs.getObject("last_checked_at", OffsetDateTime.class);
        return new LinkDTO(rs.getString("url"), lastChecked != null ? lastChecked.toInstant() : null);
    };

    @Override
    public LinkDTO save(String url) {
        return jdbcClient
                .sql(
                        "INSERT INTO links (url) VALUES (:url) ON CONFLICT (url) DO NOTHING RETURNING url, last_checked_at")
                .param("url", url)
                .query(LINK_MAPPER)
                .optional()
                .orElseGet(() -> findByUrl(url).orElseThrow());
    }

    @Override
    public Optional<LinkDTO> findByUrl(String url) {
        return jdbcClient
                .sql("SELECT url, last_checked_at FROM links WHERE url = :url")
                .param("url", url)
                .query(LINK_MAPPER)
                .optional();
    }

    @Override
    public Optional<LinkDTO> deleteByUrl(String url) {
        return jdbcClient
                .sql("DELETE FROM links WHERE url = :url RETURNING url, last_checked_at")
                .param("url", url)
                .query(LINK_MAPPER)
                .optional();
    }

    @Override
    public List<LinkDTO> findAll() {
        return jdbcClient
                .sql("SELECT url, last_checked_at FROM links")
                .query(LINK_MAPPER)
                .list();
    }

    @Override
    public List<String> findAllUrls() {
        return jdbcClient
                .sql("SELECT url FROM links")
                .query((rs, _) -> rs.getString("url"))
                .list();
    }

    @Override
    public boolean updateLastCheckedIfNewer(String url, Instant time) {
        int rows = jdbcClient
                .sql("""
                    UPDATE links SET last_checked_at = :time
                    WHERE url = :url AND (last_checked_at IS NULL OR last_checked_at < :time)
                    """)
                .param("time", OffsetDateTime.ofInstant(time, ZoneOffset.UTC))
                .param("url", url)
                .update();
        return rows > 0;
    }
}
