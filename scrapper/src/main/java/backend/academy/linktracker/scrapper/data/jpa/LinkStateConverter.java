package backend.academy.linktracker.scrapper.data.jpa;

import backend.academy.linktracker.scrapper.data.model.LinkState;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Converter
@RequiredArgsConstructor
public class LinkStateConverter implements AttributeConverter<LinkState, String> {
    private final ObjectMapper objectMapper;

    @Override
    public @Nullable String convertToDatabaseColumn(@Nullable LinkState state) {
        if (state == null) return null;
        try {
            return objectMapper.writeValueAsString(state);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize LinkState", e);
        }
    }

    @Override
    public @Nullable LinkState convertToEntityAttribute(@Nullable String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, LinkState.class);
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize LinkState, treating as null: {}", e.getMessage());
            return null;
        }
    }
}
