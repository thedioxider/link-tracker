package backend.academy.linktracker.bot.kafka;

import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.LinkUpdateNotifier;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.transport", havingValue = "kafka")
@RequiredArgsConstructor
public class KafkaUpdateListener {

    private final LinkUpdateNotifier notifier;

    @KafkaListener(topics = "${app.kafka.topic-name}")
    public void onLinkUpdate(LinkUpdate update) {
        notifier.notify(update.url().toString(), update.description(), update.tgChatIds());
    }
}
