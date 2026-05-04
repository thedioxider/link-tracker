package backend.academy.linktracker.scrapper.properties;

import org.jspecify.annotations.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.database")
@Validated
public record DatabaseProperties(
        @DefaultValue("SQL") @NonNull AccessType accessType) {
    public enum AccessType {
        SQL,
        ORM,
        INMEMORY
    }
}
