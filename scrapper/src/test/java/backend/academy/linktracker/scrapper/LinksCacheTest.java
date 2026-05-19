package backend.academy.linktracker.scrapper;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.data.ChatService;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class LinksCacheTest implements WithAssertions {

    private static final String LINKS_CACHE = "links";

    @MockitoBean
    LinkUpdatesScheduler scheduler;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ChatService chatService;

    @Autowired
    CacheManager cacheManager;

    @Test
    void getLinks_populatesCache() throws Exception {
        long chatId = 6001;
        chatService.register(chatId);

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId)).andExpect(status().isOk());

        assertThat(cacheManager.getCache(LINKS_CACHE).get(chatId)).isNotNull();
    }

    @Test
    void trackLink_evictsCache() throws Exception {
        long chatId = 6002;
        chatService.register(chatId);

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId));
        assertThat(cacheManager.getCache(LINKS_CACHE).get(chatId)).isNotNull();

        mockMvc.perform(post("/links")
                .header("Tg-Chat-Id", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"url": "https://github.com/cache-evict/repo", "tags": [], "filters": []}
                        """));

        assertThat(cacheManager.getCache(LINKS_CACHE).get(chatId)).isNull();
    }

    @Test
    void untrackLink_evictsCache() throws Exception {
        long chatId = 6003;
        chatService.register(chatId);

        mockMvc.perform(post("/links")
                .header("Tg-Chat-Id", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"url": "https://github.com/cache-untrack/repo", "tags": [], "filters": []}
                        """));

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId));
        assertThat(cacheManager.getCache(LINKS_CACHE).get(chatId)).isNotNull();

        mockMvc.perform(delete("/links")
                .header("Tg-Chat-Id", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"url": "https://github.com/cache-untrack/repo"}
                        """));

        assertThat(cacheManager.getCache(LINKS_CACHE).get(chatId)).isNull();
    }

    @Test
    void cacheEntry_expiresAfterTtl() throws Exception {
        long chatId = 6004;
        chatService.register(chatId);

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId));
        assertThat(cacheManager.getCache(LINKS_CACHE).get(chatId)).isNotNull();

        await().atMost(5, SECONDS)
                .until(() -> cacheManager.getCache(LINKS_CACHE).get(chatId) == null);
    }
}
