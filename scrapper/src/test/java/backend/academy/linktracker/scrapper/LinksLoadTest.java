package backend.academy.linktracker.scrapper;

import static java.util.concurrent.TimeUnit.SECONDS;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.LongConsumer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@EnabledIfSystemProperty(named = "load-tests", matches = "true")
class LinksLoadTest {

    static final int CHATS = 1000;
    static final int LINKS_PER_CHAT = 100;
    static final int THREADS = Runtime.getRuntime().availableProcessors();
    static final long RAMP_UP_MS = 60_000;
    static final long STAGE_MS = 300_000;
    static final long BASE_CHAT_ID = 10_000;
    static final long MUTATION_BASE_CHAT_ID = 11_000;
    static final int MUTATION_CHATS = 1000;

    @MockitoBean
    LinkUpdatesScheduler scheduler;

    static final AtomicLong mutationCounter = new AtomicLong();

    final RestTemplate restTemplate = new RestTemplate();

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    CacheManager cacheManager;

    @BeforeAll
    static void seedData(@Autowired JdbcTemplate jdbc) {
        List<Object[]> chatRows = new ArrayList<>(CHATS + MUTATION_CHATS);
        for (int i = 0; i < CHATS; i++) {
            chatRows.add(new Object[] {BASE_CHAT_ID + i});
        }
        for (int i = 0; i < MUTATION_CHATS; i++) {
            chatRows.add(new Object[] {MUTATION_BASE_CHAT_ID + i});
        }
        jdbc.batchUpdate("INSERT INTO chats (chat_id) VALUES (?) ON CONFLICT DO NOTHING", chatRows);

        List<Object[]> linkRows = new ArrayList<>(LINKS_PER_CHAT);
        for (int i = 0; i < LINKS_PER_CHAT; i++) {
            linkRows.add(new Object[] {"https://github.com/load-test/repo-" + i});
        }
        jdbc.batchUpdate("INSERT INTO links (url) VALUES (?) ON CONFLICT DO NOTHING", linkRows);

        List<Long> linkIds =
                jdbc.queryForList("SELECT id FROM links WHERE url LIKE 'https://github.com/load-test/%'", Long.class);

        List<Object[]> subRows = new ArrayList<>(CHATS * LINKS_PER_CHAT);
        for (int i = 0; i < CHATS; i++) {
            long chatId = BASE_CHAT_ID + i;
            for (long linkId : linkIds) {
                subRows.add(new Object[] {chatId, linkId});
            }
        }
        jdbc.batchUpdate("INSERT INTO subscriptions (chat_id, link_id) VALUES (?, ?) ON CONFLICT DO NOTHING", subRows);
    }

    @Test
    @Order(1)
    void scenario_withoutCache() throws InterruptedException {
        // evict before each GET simulates no-cache path; adds ~1 Redis RTT per request (sub-ms, negligible vs DB)
        runScenario("Without cache", chatId -> cacheManager.getCache("links").evict(chatId));
    }

    @Test
    @Order(2)
    void scenario_withCache() throws InterruptedException {
        runScenario("With Valkey cache", chatId -> {});
    }

    void runScenario(String name, LongConsumer beforeGet) throws InterruptedException {
        System.out.printf(
                "%n>>> Starting: %s | threads=%d ramp-up=%.0fs stage=%.0fs%n",
                name, THREADS, RAMP_UP_MS / 1000.0, STAGE_MS / 1000.0);
        long totalMs = RAMP_UP_MS + STAGE_MS;
        AtomicBoolean running = new AtomicBoolean(true);
        LongAdder ok = new LongAdder();
        LongAdder errors = new LongAdder();

        List<List<Long>> perThreadLatencies = new ArrayList<>(THREADS);
        for (int i = 0; i < THREADS; i++) {
            perThreadLatencies.add(new ArrayList<>());
        }

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);

        for (int t = 0; t < THREADS; t++) {
            final int tid = t;
            final List<Long> latencies = perThreadLatencies.get(tid);
            final long threadDelay = (long) tid * (RAMP_UP_MS / THREADS);

            executor.submit(() -> {
                try {
                    Thread.sleep(threadDelay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                Random rng = new Random(tid);
                long reqIdx = 0;
                while (running.get()) {
                    long chatId = BASE_CHAT_ID + rng.nextInt(CHATS);
                    long reqStart = System.nanoTime();
                    boolean success;
                    try {
                        if (reqIdx % 100 == 99) {
                            success = doPost();
                        } else {
                            beforeGet.accept(chatId);
                            success = doGet(chatId);
                        }
                    } catch (Exception e) {
                        success = false;
                    }
                    latencies.add((System.nanoTime() - reqStart) / 1_000_000L);
                    if (success) ok.increment();
                    else errors.increment();
                    reqIdx++;
                }
            });
        }

        Thread.sleep(totalMs);
        running.set(false);
        executor.shutdown();
        executor.awaitTermination(30, SECONDS);

        List<Long> all = new ArrayList<>();
        for (List<Long> tl : perThreadLatencies) all.addAll(tl);
        Collections.sort(all);

        long total = ok.sum() + errors.sum();
        long avg = all.isEmpty() ? 0 : all.stream().mapToLong(l -> l).sum() / all.size();
        long p50 = all.isEmpty() ? 0 : all.get(all.size() / 2);
        long p99 = all.isEmpty() ? 0 : all.get((int) (all.size() * 0.99));
        double rps = total * 1000.0 / totalMs;

        System.out.printf("%n=== Load Test: %s ===%n%n", name);
        System.out.printf("Config%n");
        System.out.printf("  Threads    %d%n", THREADS);
        System.out.printf(
                "  Duration   %.0f s  (ramp-up %.0f s + stage %.0f s)%n%n",
                totalMs / 1000.0, RAMP_UP_MS / 1000.0, STAGE_MS / 1000.0);
        System.out.printf("Throughput%n");
        System.out.printf("  Total      %,d requests%n", total);
        System.out.printf("  RPS        %.1f req/s%n%n", rps);
        System.out.printf("Latency%n");
        System.out.printf("  Avg        %d ms%n", avg);
        System.out.printf("  p50        %d ms%n", p50);
        System.out.printf("  p99        %d ms%n%n", p99);
        System.out.printf("Status%n");
        System.out.printf("  2xx        %,d%n", ok.sum());
        System.out.printf("  Errors     %,d%n%n", errors.sum());
    }

    boolean doGet(long chatId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        ResponseEntity<String> resp = restTemplate.exchange(
                "http://localhost:" + port + "/links", HttpMethod.GET, new HttpEntity<>(headers), String.class);
        return resp.getStatusCode().is2xxSuccessful();
    }

    boolean doPost() {
        long idx = mutationCounter.getAndIncrement();
        long chatId = MUTATION_BASE_CHAT_ID + (idx % MUTATION_CHATS);
        String url = "https://github.com/load-mutation/link-" + idx;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"url\": \"" + url + "\", \"tags\": [], \"filters\": []}";

        ResponseEntity<String> resp = restTemplate.exchange(
                "http://localhost:" + port + "/links", HttpMethod.POST, new HttpEntity<>(body, headers), String.class);
        return resp.getStatusCode().is2xxSuccessful();
    }
}
