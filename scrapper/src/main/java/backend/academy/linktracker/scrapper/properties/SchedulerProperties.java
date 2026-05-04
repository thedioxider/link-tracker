package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Duration;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.scheduler")
@Validated
public record SchedulerProperties(
        @NonNull Duration interval,
        @Min(50) @Max(500) int batchSize,
        @Min(1) @Max(64) int threadPoolSize) {}
