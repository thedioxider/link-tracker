package backend.academy.linktracker.scrapper.properties;

import java.time.Duration;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.scheduler")
@Validated
public record SchedulerProperties(@NonNull Duration interval) {}
