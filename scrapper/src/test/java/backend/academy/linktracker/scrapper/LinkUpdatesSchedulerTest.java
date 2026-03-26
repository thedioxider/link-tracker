package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

import backend.academy.linktracker.scrapper.data.ChatRepository;
import backend.academy.linktracker.scrapper.data.LinkRepository;
import java.util.List;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class LinkUpdatesSchedulerTest implements WithAssertions {
    @Autowired
    LinkUpdatesScheduler scheduler;

    @Autowired
    ChatRepository chatRepository;

    @Autowired
    LinkRepository linkRepository;

    @BeforeEach
    void setup() {
        // Stub bot /updates endpoint
        stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)));
    }

    @Test
    void schedulerNotifiesSubscribedUsers_github() {
        long chatId = 700;
        if (!chatRepository.exists(chatId)) {
            chatRepository.register(chatId);
        }
        linkRepository.track(chatId, "https://github.com/owner/repo", List.of(), List.of());

        stubFor(get(urlEqualTo("/repos/owner/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                {
                                    "id": 1,
                                    "full_name": "owner/repo",
                                    "updated_at": "2026-03-26T10:00:00Z"
                                }
                                """)));

        // First run stores the timestamp
        scheduler.checkLinksForUpdates();
        // Second run with a newer timestamp triggers notification
        stubFor(get(urlEqualTo("/repos/owner/repo"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                {
                                    "id": 1,
                                    "full_name": "owner/repo",
                                    "updated_at": "2026-03-26T11:00:00Z"
                                }
                                """)));
        scheduler.checkLinksForUpdates();

        verify(postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void schedulerHandlesGitHubApiError() {
        long chatId = 701;
        if (!chatRepository.exists(chatId)) {
            chatRepository.register(chatId);
        }
        linkRepository.track(chatId, "https://github.com/error/repo", List.of(), List.of());

        stubFor(get(urlEqualTo("/repos/error/repo"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{\"message\": \"Internal Server Error\"}")));

        // Should not throw — error is caught and logged
        assertThatCode(() -> scheduler.checkLinksForUpdates()).doesNotThrowAnyException();
    }

    @Test
    void schedulerNotifiesSubscribedUsers_stackoverflow() {
        long chatId = 702;
        if (!chatRepository.exists(chatId)) {
            chatRepository.register(chatId);
        }
        linkRepository.track(chatId, "https://stackoverflow.com/questions/12345", List.of(), List.of());

        stubFor(get(urlMatching("/questions/12345.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                {
                                    "items": [{
                                        "question_id": 12345,
                                        "last_activity_date": 1711440000,
                                        "title": "Test question"
                                    }],
                                    "has_more": false,
                                    "quota_max": 300,
                                    "quota_remaining": 299
                                }
                                """)));

        // First run stores the timestamp
        scheduler.checkLinksForUpdates();

        // Second run with newer activity
        stubFor(get(urlMatching("/questions/12345.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                {
                                    "items": [{
                                        "question_id": 12345,
                                        "last_activity_date": 1711450000,
                                        "title": "Test question"
                                    }],
                                    "has_more": false,
                                    "quota_max": 300,
                                    "quota_remaining": 298
                                }
                                """)));
        scheduler.checkLinksForUpdates();

        verify(postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void schedulerHandlesStackOverflowApiError() {
        long chatId = 703;
        if (!chatRepository.exists(chatId)) {
            chatRepository.register(chatId);
        }
        linkRepository.track(chatId, "https://stackoverflow.com/questions/99999", List.of(), List.of());

        stubFor(get(urlMatching("/questions/99999.*"))
                .willReturn(aResponse()
                        .withStatus(503)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{}")));

        assertThatCode(() -> scheduler.checkLinksForUpdates()).doesNotThrowAnyException();
    }
}
