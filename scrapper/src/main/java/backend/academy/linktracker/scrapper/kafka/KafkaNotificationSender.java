package backend.academy.linktracker.scrapper.kafka;

import backend.academy.linktracker.scrapper.NotificationSender;
import backend.academy.linktracker.scrapper.client.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.properties.KafkaProperties;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.transport", havingValue = "kafka")
@RequiredArgsConstructor
public class KafkaNotificationSender implements NotificationSender {

    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    @Override
    public void sendLinkUpdate(URI url, String description, List<Long> chatIds) {
        kafkaTemplate.send(kafkaProperties.topicName(), url.toString(), new LinkUpdate(0, url, description, chatIds));
    }
}
