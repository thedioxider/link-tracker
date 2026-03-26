package backend.academy.linktracker.bot.commands;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;

import backend.academy.linktracker.bot.TelegramBotListener;
import backend.academy.linktracker.bot.TelegramLoggedBot;
import backend.academy.linktracker.bot.commands.states.ChatStateRepository;
import com.google.gson.Gson;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@ActiveProfiles("test")
@EnableWireMock
class BotCommandTest implements WithAssertions {
    private static final Gson GSON = new Gson();

    @MockitoBean
    TelegramBotListener telegramBotListener;

    @MockitoBean
    TelegramLoggedBot telegramLoggedBot;

    @Autowired
    ChatStateRepository stateRepository;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);
    }

    private Message msg(long chatId, String text) {
        return GSON.fromJson("""
                {"message_id": 1, "chat": {"id": %d}, "text": "%s", "date": 1711440000}
                """.formatted(chatId, text), Message.class);
    }

    private void send(long chatId, String text) {
        stateRepository.getChatState(chatId).handleMessage(msg(chatId, text));
    }

    private List<String> capturedTexts() {
        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        Mockito.verify(telegramLoggedBot, atLeast(1)).sendMessage(captor.capture());
        return captor.getAllValues().stream()
                .map(sm -> sm.getParameters().get("text").toString())
                .toList();
    }

    private void stubRegisterChat(long chatId) {
        stubFor(post(urlEqualTo("/tg-chat/" + chatId))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)));
    }

    private void stubTrackLink() {
        stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                        {"id": 1, "url": "https://github.com/user/repo", "tags": ["work"], "filters": []}
                        """)));
    }

    private void stubTrackLinkDuplicate() {
        stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(409)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                        {"code": 409, "description": "Link already tracked", "exceptionName": "DuplicateLinkException", "exceptionMessage": "", "stacktrace": []}
                        """)));
    }

    private void stubGetLinks(String body) {
        stubFor(get(urlMatching("/links.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    // --- Test 1: /track + valid URL + tags → data saved ---

    @Test
    void track_validUrl_withTags_savesData() {
        long chatId = 1001;
        stubRegisterChat(chatId);
        stubTrackLink();

        send(chatId, "/start");
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);

        send(chatId, "/track");
        send(chatId, "https://github.com/user/repo");
        send(chatId, "work");
        send(chatId, "/submit");

        verify(postRequestedFor(urlEqualTo("/links")));

        List<String> texts = capturedTexts();
        assertThat(texts).anyMatch(t -> t.contains("отслеживается"));
    }

    // --- Test 2: /track + invalid URL → error message ---

    @Test
    void track_invalidUrl_sendsError() {
        long chatId = 1002;
        stubRegisterChat(chatId);

        send(chatId, "/start");
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);

        send(chatId, "/track");
        send(chatId, "tbank://github.com/user/repo");

        List<String> texts = capturedTexts();
        assertThat(texts).anyMatch(t -> t.contains("Некорректный формат ссылки"));
    }

    // --- Test 3: /track + duplicate → "already tracked" ---

    @Test
    void track_duplicate_sendsAlreadyTracked() {
        long chatId = 1003;
        stubRegisterChat(chatId);
        stubTrackLinkDuplicate();

        send(chatId, "/start");
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);

        send(chatId, "/track");
        send(chatId, "https://github.com/user/repo");
        send(chatId, "/submit");

        List<String> texts = capturedTexts();
        assertThat(texts).anyMatch(t -> t.contains("уже отслеживается"));
    }

    // --- Test 4: /list with subscriptions → list ---

    @Test
    void list_withSubscriptions_showsList() {
        long chatId = 1004;
        stubRegisterChat(chatId);
        stubGetLinks("""
                {"links": [{"id": 1, "url": "https://github.com/user/repo", "tags": ["work"], "filters": []}], "size": 1}
                """);

        send(chatId, "/start");
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);

        send(chatId, "/list");

        List<String> texts = capturedTexts();
        assertThat(texts).anyMatch(t -> t.contains("github.com/user/repo"));
    }

    // --- Test 5: /list without subscriptions → "no subscriptions" ---

    @Test
    void list_noSubscriptions_sendsEmptyMessage() {
        long chatId = 1005;
        stubRegisterChat(chatId);
        stubGetLinks("""
                {"links": [], "size": 0}
                """);

        send(chatId, "/start");
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);

        send(chatId, "/list");

        List<String> texts = capturedTexts();
        assertThat(texts).anyMatch(t -> t.contains("отсутствуют"));
    }

    // --- Test 6: /list <tag> → filtered list ---

    @Test
    void list_withTag_sendsFilteredList() {
        long chatId = 1006;
        stubRegisterChat(chatId);
        stubGetLinks("""
                {"links": [
                    {"id": 1, "url": "https://github.com/user/repo", "tags": ["work"], "filters": []},
                    {"id": 2, "url": "https://github.com/other/repo", "tags": ["hobby"], "filters": []}
                ], "size": 2}
                """);

        send(chatId, "/start");
        Mockito.reset(telegramLoggedBot);
        Mockito.when(telegramLoggedBot.sendMessage(any())).thenReturn(true);

        send(chatId, "/list work");

        List<String> texts = capturedTexts();
        assertThat(texts).anyMatch(t -> t.contains("github.com/user/repo") && !t.contains("other/repo"));
    }
}
