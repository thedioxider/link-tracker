package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.github")
@Validated
public record GithubProperties(
        @NotEmpty String token, @NotEmpty @URL String baseUrl) {}
