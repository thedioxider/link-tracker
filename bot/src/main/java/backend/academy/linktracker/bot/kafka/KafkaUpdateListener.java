package backend.academy.linktracker.bot.kafka;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.LinkUpdateNotifier;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
@ConditionalOnProperty(name = "app.transport", havingValue = "kafka")
@RequiredArgsConstructor
public class KafkaUpdateListener {

    private final LinkUpdateNotifier notifier;

    @KafkaListener(topics = "${app.kafka.topic-name}")
    public void onLinkUpdate(@Valid LinkUpdate update) {
        notifier.notify(update.url().toString(), update.description(), update.tgChatIds());
    }
}
