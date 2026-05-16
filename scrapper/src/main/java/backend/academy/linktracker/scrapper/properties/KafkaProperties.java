package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.kafka")
@Validated
@ConditionalOnProperty(name = "app.transport", havingValue = "kafka")
public record KafkaProperties(
        @NotBlank String topicName,
        @Positive int partitions,
        @Positive short replicas,
        @Positive short minInSyncReplicas) {}
