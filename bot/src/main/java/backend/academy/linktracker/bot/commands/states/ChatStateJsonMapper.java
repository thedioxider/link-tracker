package backend.academy.linktracker.bot.commands.states;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatStateJsonMapper {
    private final ObjectMapper objectMapper;

    public String serialize(ChatState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize ChatState", e);
        }
    }

    public ChatState deserialize(String json) {
        try {
            return objectMapper.readValue(json, ChatState.class);
        } catch (JacksonException e) {
            log.atWarn().addKeyValue("json", json).log("Failed to deserialize ChatState, falling back to default");
            return new DefaultState();
        }
    }
}
