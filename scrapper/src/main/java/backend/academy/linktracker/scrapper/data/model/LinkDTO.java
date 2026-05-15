package backend.academy.linktracker.scrapper.data.model;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record LinkDTO(
        String url,
        @Nullable Instant lastCheckedAt,
        @Nullable LinkState state) {}
