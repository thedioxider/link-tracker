package backend.academy.linktracker.scrapper.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class TgChatControllerTest implements WithAssertions {
    @Autowired
    MockMvc mockMvc;

    @Test
    void registerChat_returns200() throws Exception {
        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());
    }

    @Test
    void registerChat_duplicate_returns409() throws Exception {
        mockMvc.perform(post("/tg-chat/100"));
        mockMvc.perform(post("/tg-chat/100"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("409"));
    }

    @Test
    void deleteChat_notRegistered_returns404() throws Exception {
        mockMvc.perform(delete("/tg-chat/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("404"));
    }

    @Test
    void deleteChat_registered_returns200() throws Exception {
        mockMvc.perform(post("/tg-chat/200"));
        mockMvc.perform(delete("/tg-chat/200")).andExpect(status().isOk());
    }
}
