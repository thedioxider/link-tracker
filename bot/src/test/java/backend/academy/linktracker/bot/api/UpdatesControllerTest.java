package backend.academy.linktracker.bot.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.bot.TelegramBotListener;
import backend.academy.linktracker.bot.TelegramLoggedBot;
import backend.academy.linktracker.bot.TestcontainersConfiguration;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
class UpdatesControllerTest implements WithAssertions {
    @MockitoBean
    TelegramBotListener telegramBotListener;

    @MockitoBean
    TelegramLoggedBot telegramLoggedBot;

    @Autowired
    MockMvc mockMvc;

    @Test
    void validUpdate_returns200() throws Exception {
        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "id": 1,
                                    "url": "https://github.com/test/repo",
                                    "description": "New activity",
                                    "tgChatIds": [123, 456]
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void missingUrl_returns400() throws Exception {
        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "id": 1,
                                    "description": "New activity",
                                    "tgChatIds": [123]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blankDescription_returns400() throws Exception {
        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "id": 1,
                                    "url": "https://github.com/test/repo",
                                    "description": "",
                                    "tgChatIds": [123]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emptyChatIds_returns400() throws Exception {
        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                                {
                                    "id": 1,
                                    "url": "https://github.com/test/repo",
                                    "description": "New activity",
                                    "tgChatIds": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
