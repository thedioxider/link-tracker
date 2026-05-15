package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.model.LinkState;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@Converter
@RequiredArgsConstructor
public class LinkStateConverter implements AttributeConverter<LinkState, String> {
    private final JsonMapper jsonMapper;

    @Override
    public @Nullable String convertToDatabaseColumn(@Nullable LinkState state) {
        if (state == null) return null;
        try {
            return jsonMapper.writeValueAsString(state);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Failed to serialize LinkState", e);
        }
    }

    @Override
    public @Nullable LinkState convertToEntityAttribute(@Nullable String json) {
        if (json == null) return null;
        try {
            return jsonMapper.readValue(json, LinkState.class);
        } catch (JacksonException e) {
            log.warn("Failed to deserialize LinkState, treating as null: {}", e.getMessage());
            return null;
        }
    }
}
