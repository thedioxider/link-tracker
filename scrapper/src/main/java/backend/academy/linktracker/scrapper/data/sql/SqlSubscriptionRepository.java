package backend.academy.linktracker.scrapper.data.sql;

import backend.academy.linktracker.scrapper.data.SubscriptionRepository;
import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.database.access-type", havingValue = "SQL")
@RequiredArgsConstructor
public class SqlSubscriptionRepository implements SubscriptionRepository {
    private final JdbcClient jdbcClient;

    private record SubscriptionRow(long subscriptionId, long chatId, String url, Instant lastCheckedAt) {}

    private static final RowMapper<SubscriptionRow> ROW_MAPPER = (rs, _) -> {
        OffsetDateTime lastChecked = rs.getObject("last_checked_at", OffsetDateTime.class);
        return new SubscriptionRow(
                rs.getLong("subscription_id"),
                rs.getLong("chat_id"),
                rs.getString("url"),
                lastChecked != null ? lastChecked.toInstant() : null);
    };

    private static final String SELECT_BASE = """
            SELECT s.id AS subscription_id, s.chat_id, l.url, l.last_checked_at
            FROM subscriptions s
            JOIN links l ON s.link_id = l.id
            """;

    private SubscriptionDTO toDTO(SubscriptionRow row) {
        List<String> tags = jdbcClient
                .sql("SELECT name FROM subscription_tags WHERE subscription_id = :id")
                .param("id", row.subscriptionId())
                .query((rs, _) -> rs.getString("name"))
                .list();
        List<String> filters = jdbcClient
                .sql("SELECT name FROM subscription_filters WHERE subscription_id = :id")
                .param("id", row.subscriptionId())
                .query((rs, _) -> rs.getString("name"))
                .list();
        return new SubscriptionDTO(
                new ChatDTO(row.chatId()),
                new LinkDTO(row.url(), row.lastCheckedAt()),
                tags,
                filters);
    }

    @Override
    @Transactional
    public Optional<SubscriptionDTO> save(long chatId, String url, List<String> tags, List<String> filters) {
        Optional<Long> subscriptionId = jdbcClient
                .sql("""
                    INSERT INTO subscriptions (chat_id, link_id)
                    SELECT :chatId, l.id FROM links l WHERE l.url = :url
                    ON CONFLICT DO NOTHING
                    RETURNING id
                    """)
                .param("chatId", chatId)
                .param("url", url)
                .query((rs, _) -> rs.getLong("id"))
                .optional();

        if (subscriptionId.isEmpty()) {
            return Optional.empty();
        }

        long id = subscriptionId.orElseThrow();
        for (String tag : tags) {
            jdbcClient
                    .sql("INSERT INTO subscription_tags (subscription_id, name) VALUES (:id, :name)")
                    .param("id", id)
                    .param("name", tag)
                    .update();
        }
        for (String filter : filters) {
            jdbcClient
                    .sql("INSERT INTO subscription_filters (subscription_id, name) VALUES (:id, :name)")
                    .param("id", id)
                    .param("name", filter)
                    .update();
        }

        return findByChatIdAndUrl(chatId, url);
    }

    @Override
    @Transactional
    public Optional<SubscriptionDTO> deleteByChatIdAndUrl(long chatId, String url) {
        Optional<SubscriptionDTO> existing = findByChatIdAndUrl(chatId, url);
        if (existing.isPresent()) {
            jdbcClient
                    .sql("""
                        DELETE FROM subscriptions
                        WHERE chat_id = :chatId
                        AND link_id = (SELECT id FROM links WHERE url = :url)
                        """)
                    .param("chatId", chatId)
                    .param("url", url)
                    .update();
        }
        return existing;
    }

    @Override
    public Optional<SubscriptionDTO> findByChatIdAndUrl(long chatId, String url) {
        return jdbcClient
                .sql(SELECT_BASE + "WHERE s.chat_id = :chatId AND l.url = :url")
                .param("chatId", chatId)
                .param("url", url)
                .query(ROW_MAPPER)
                .optional()
                .map(this::toDTO);
    }

    @Override
    public List<SubscriptionDTO> findAllByChatId(long chatId) {
        return jdbcClient
                .sql(SELECT_BASE + "WHERE s.chat_id = :chatId")
                .param("chatId", chatId)
                .query(ROW_MAPPER)
                .list()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public List<Long> findChatIdsByUrl(String url) {
        return jdbcClient
                .sql("SELECT s.chat_id FROM subscriptions s JOIN links l ON s.link_id = l.id WHERE l.url = :url")
                .param("url", url)
                .query((rs, _) -> rs.getLong("chat_id"))
                .list();
    }

    @Override
    public List<SubscriptionDTO> findAllByUrl(String url) {
        return jdbcClient
                .sql(SELECT_BASE + "WHERE l.url = :url")
                .param("url", url)
                .query(ROW_MAPPER)
                .list()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public List<SubscriptionDTO> findAllByChatIdAndTag(long chatId, String tag) {
        return jdbcClient
                .sql(SELECT_BASE + """
                    WHERE s.chat_id = :chatId
                    AND EXISTS (SELECT 1 FROM subscription_tags st WHERE st.subscription_id = s.id AND st.name = :tag)
                    """)
                .param("chatId", chatId)
                .param("tag", tag)
                .query(ROW_MAPPER)
                .list()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public void addTag(long chatId, String url, String tag) {
        jdbcClient
                .sql("""
                    INSERT INTO subscription_tags (subscription_id, name)
                    SELECT s.id, :tag FROM subscriptions s
                    JOIN links l ON s.link_id = l.id
                    WHERE s.chat_id = :chatId AND l.url = :url
                    ON CONFLICT DO NOTHING
                    """)
                .param("chatId", chatId)
                .param("url", url)
                .param("tag", tag)
                .update();
    }

    @Override
    public void removeTag(long chatId, String url, String tag) {
        jdbcClient
                .sql("""
                    DELETE FROM subscription_tags
                    WHERE subscription_id = (
                        SELECT s.id FROM subscriptions s
                        JOIN links l ON s.link_id = l.id
                        WHERE s.chat_id = :chatId AND l.url = :url
                    ) AND name = :tag
                    """)
                .param("chatId", chatId)
                .param("url", url)
                .param("tag", tag)
                .update();
    }

    @Override
    public boolean existsByChatIdAndUrl(long chatId, String url) {
        return jdbcClient
                .sql("""
                    SELECT EXISTS(
                        SELECT 1 FROM subscriptions s
                        JOIN links l ON s.link_id = l.id
                        WHERE s.chat_id = :chatId AND l.url = :url
                    )
                    """)
                .param("chatId", chatId)
                .param("url", url)
                .query((rs, _) -> rs.getBoolean(1))
                .single();
    }
}
