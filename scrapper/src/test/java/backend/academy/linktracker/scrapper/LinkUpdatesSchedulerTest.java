package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

import backend.academy.linktracker.scrapper.data.ChatService;
import backend.academy.linktracker.scrapper.data.LinkService;
import java.util.List;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class LinkUpdatesSchedulerTest implements WithAssertions {
    @Autowired
    NotificationSender notificationSender;

    @Autowired
    LinkUpdatesScheduler scheduler;

    @Autowired
    ChatService chatService;

    @Autowired
    LinkService linkService;

    @BeforeEach
    void setup() {
        // Stub bot /updates endpoint
        stubFor(post(urlEqualTo("/updates"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)));
    }

    @Test
    void restTransport_wiresBotNotificationSender() {
        assertThat(notificationSender).isInstanceOf(BotNotificationSender.class);
    }

    @Test
    void schedulerNotifiesSubscribedUsers_github() {
        long chatId = 700;
        if (!chatService.exists(chatId)) {
            chatService.register(chatId);
        }
        linkService.track(chatId, "https://github.com/owner/repo", List.of(), List.of());

        // First run: no issues yet — initialize state
        stubFor(get(urlPathEqualTo("/repos/owner/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]")));
        scheduler.checkLinksForUpdates();

        // Second run: new issue appears — triggers notification
        String issueTitle = "Fix crash on startup";
        String issueBody = "The app crashes when started with no config.";
        String issueAuthor = "alice";
        stubFor(get(urlPathEqualTo("/repos/owner/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                [{
                                    "number": 42,
                                    "title": "%s",
                                    "body": "%s",
                                    "user": {"login": "%s"},
                                    "created_at": "2026-01-01T00:00:00Z"
                                }]
                                """.formatted(issueTitle, issueBody, issueAuthor))));
        scheduler.checkLinksForUpdates();

        verify(postRequestedFor(urlEqualTo("/updates"))
                .withRequestBody(containing("42"))
                .withRequestBody(containing(issueTitle))
                .withRequestBody(containing(issueAuthor))
                .withRequestBody(containing(issueBody)));
    }

    @Test
    void schedulerHandlesGitHubApiError() {
        long chatId = 701;
        if (!chatService.exists(chatId)) {
            chatService.register(chatId);
        }
        linkService.track(chatId, "https://github.com/error/repo", List.of(), List.of());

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
        if (!chatService.exists(chatId)) {
            chatService.register(chatId);
        }
        linkService.track(chatId, "https://stackoverflow.com/questions/12345", List.of(), List.of());

        String questionTitle = "How to fix NullPointerException?";
        String answerAuthor = "bob";
        String answerBody = "You should check for null before calling the method.";

        String questionResponse = """
                {"items": [{"question_id": 12345, "title": "%s", "last_activity_date": 1711440000}],
                 "has_more": false, "quota_max": 300, "quota_remaining": 299}
                """.formatted(questionTitle);

        // First run: no answers yet — initialize state
        stubFor(get(urlPathEqualTo("/questions/12345"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(questionResponse)));
        stubFor(get(urlPathEqualTo("/questions/12345/answers"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(
                                "{\"items\": [], \"has_more\": false, \"quota_max\": 300, \"quota_remaining\": 299}")));
        scheduler.checkLinksForUpdates();

        // Second run: new answer appears — triggers notification
        stubFor(get(urlPathEqualTo("/questions/12345/answers"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                        {"items": [{"answer_id": 99, "owner": {"display_name": "%s"},
                                    "creation_date": 1711450000, "body": "%s"}],
                         "has_more": false, "quota_max": 300, "quota_remaining": 298}
                        """.formatted(answerAuthor, answerBody))));
        scheduler.checkLinksForUpdates();

        verify(postRequestedFor(urlEqualTo("/updates"))
                .withRequestBody(containing(questionTitle))
                .withRequestBody(containing(answerAuthor))
                .withRequestBody(containing(answerBody)));
    }

    @Test
    void schedulerHandlesStackOverflowApiError() {
        long chatId = 703;
        if (!chatService.exists(chatId)) {
            chatService.register(chatId);
        }
        linkService.track(chatId, "https://stackoverflow.com/questions/99999", List.of(), List.of());

        stubFor(get(urlMatching("/questions/99999.*"))
                .willReturn(aResponse()
                        .withStatus(503)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{}")));

        assertThatCode(() -> scheduler.checkLinksForUpdates()).doesNotThrowAnyException();
    }

    @Test
    void batchIsolation_failingLinkDoesNotBlockSucceedingLink() {
        long failChat = 710;
        long goodChat = 711;
        if (!chatService.exists(failChat)) chatService.register(failChat);
        if (!chatService.exists(goodChat)) chatService.register(goodChat);
        linkService.track(failChat, "https://github.com/failing/repo", List.of(), List.of());
        linkService.track(goodChat, "https://github.com/succeeding/repo", List.of(), List.of());

        stubFor(get(urlMatching("/repos/failing/repo/issues.*"))
                .willReturn(aResponse().withStatus(500)));
        stubFor(get(urlMatching("/repos/succeeding/repo/issues.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]")));

        // First run: initialize succeeding link (no issues yet), failing link errors out
        scheduler.checkLinksForUpdates();

        // Second run: succeeding link now has a new issue
        stubFor(get(urlMatching("/repos/succeeding/repo/issues.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                                [{
                                    "number": 42,
                                    "title": "New issue",
                                    "body": "body text",
                                    "user": {"login": "alice"},
                                    "created_at": "2026-01-01T00:00:00Z"
                                }]
                                """)));
        scheduler.checkLinksForUpdates();

        verify(postRequestedFor(urlEqualTo("/updates")));
    }
}
