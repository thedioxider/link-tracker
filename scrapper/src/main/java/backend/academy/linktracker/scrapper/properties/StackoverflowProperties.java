package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.stackoverflow")
@Validated
public record StackoverflowProperties(
        @NotEmpty @URL String baseUrl,
        @NotEmpty String key,
        @NotEmpty String accessToken) {}
