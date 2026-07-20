package backend.academy.linktracker.bot.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.bot.CommonIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class UpdatesControllerTest extends CommonIT {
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
