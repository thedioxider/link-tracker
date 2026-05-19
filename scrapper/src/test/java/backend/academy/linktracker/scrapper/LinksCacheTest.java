package backend.academy.linktracker.scrapper;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;

import backend.academy.linktracker.scrapper.data.ChatService;
import backend.academy.linktracker.scrapper.data.LinkService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class LinksCacheTest {

    private static final String LINKS_CACHE = "links";

    @MockitoBean
    LinkUpdatesScheduler scheduler;

    @Autowired
    ChatService chatService;

    @Autowired
    LinkService linkService;

    @Autowired
    CacheManager cacheManager;

    private boolean cached(long chatId) {
        return cacheManager.getCache(LINKS_CACHE).get(chatId) != null;
    }

    @Test
    void getLinks_populatesCache() {
        long chatId = 6001;
        chatService.register(chatId);

        linkService.findAllTracked(chatId);

        await().atMost(2, SECONDS).until(() -> cached(chatId));
    }

    @Test
    void trackLink_evictsCache() {
        long chatId = 6002;
        chatService.register(chatId);

        linkService.findAllTracked(chatId);
        await().atMost(2, SECONDS).until(() -> cached(chatId));

        linkService.track(chatId, "https://github.com/cache-evict/repo", List.of(), List.of());

        await().atMost(2, SECONDS).until(() -> !cached(chatId));
    }

    @Test
    void untrackLink_evictsCache() {
        long chatId = 6003;
        chatService.register(chatId);

        String url = "https://github.com/cache-untrack/repo";
        linkService.track(chatId, url, List.of(), List.of());

        linkService.findAllTracked(chatId);
        await().atMost(2, SECONDS).until(() -> cached(chatId));

        linkService.untrack(chatId, url);

        await().atMost(2, SECONDS).until(() -> !cached(chatId));
    }

    @Test
    void cacheEntry_expiresAfterTtl() {
        long chatId = 6004;

        cacheManager.getCache(LINKS_CACHE).put(chatId, new ArrayList<>());
        await().atMost(2, SECONDS).until(() -> cached(chatId));

        await().atMost(10, SECONDS).until(() -> !cached(chatId));
    }
}
