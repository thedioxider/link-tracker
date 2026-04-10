package backend.academy.linktracker.scrapper.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.data.ChatRepository;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class LinksControllerTest implements WithAssertions {
    private static final long CHAT_ID = 500;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ChatRepository chatRepository;

    @BeforeEach
    void registerChat() {
        if (!chatRepository.exists(CHAT_ID)) {
            chatRepository.register(CHAT_ID);
        }
    }

    @Test
    void getLinks_empty_returns200() throws Exception {
        long chatId = 501;
        chatRepository.register(chatId);

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links").isArray())
                .andExpect(jsonPath("$.links").isEmpty())
                .andExpect(jsonPath("$.size").value(0));
    }

    @Test
    void getLinks_unregisteredChat_returns404() throws Exception {
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 9999)).andExpect(status().isNotFound());
    }

    @Test
    void trackLink_valid_returns200() throws Exception {
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", CHAT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "https://github.com/test/repo", "tags": ["java"], "filters": []}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://github.com/test/repo"))
                .andExpect(jsonPath("$.tags[0]").value("java"));
    }

    @Test
    void trackLink_duplicate_returns409() throws Exception {
        long chatId = 502;
        chatRepository.register(chatId);

        String body = """
                {"url": "https://github.com/dup/repo", "tags": [], "filters": []}
                """;
        mockMvc.perform(post("/links")
                .header("Tg-Chat-Id", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("409"));
    }

    @Test
    void trackLink_invalidUrl_returns400() throws Exception {
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", CHAT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "not-a-url", "tags": [], "filters": []}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void trackLink_unregisteredChat_returns404() throws Exception {
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 9998)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "https://github.com/x/y", "tags": [], "filters": []}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void untrackLink_tracked_returns200() throws Exception {
        long chatId = 503;
        chatRepository.register(chatId);

        mockMvc.perform(post("/links")
                .header("Tg-Chat-Id", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"url": "https://github.com/del/repo", "tags": [], "filters": []}
                        """));

        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", chatId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "https://github.com/del/repo"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://github.com/del/repo"));
    }

    @Test
    void untrackLink_notTracked_returns404() throws Exception {
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", CHAT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"url": "https://github.com/nonexistent/repo"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void getLinks_afterTracking_returnsList() throws Exception {
        long chatId = 504;
        chatRepository.register(chatId);

        mockMvc.perform(post("/links")
                .header("Tg-Chat-Id", chatId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"url": "https://github.com/list/repo", "tags": ["test"], "filters": []}
                        """));

        mockMvc.perform(get("/links").header("Tg-Chat-Id", chatId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.links[0].url").value("https://github.com/list/repo"))
                .andExpect(jsonPath("$.links[0].tags[0]").value("test"));
    }
}
