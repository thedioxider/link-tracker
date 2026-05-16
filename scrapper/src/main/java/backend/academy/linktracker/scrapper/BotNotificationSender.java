package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.dto.LinkUpdate;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnExpression("'${app.transport}' != 'kafka'")
@RequiredArgsConstructor
public class BotNotificationSender implements NotificationSender {
    private final BotClient botClient;

    @Override
    public void sendLinkUpdate(URI url, String description, List<Long> chatIds) {
        botClient.sendLinkUpdate(new LinkUpdate(0, url, description, chatIds));
    }
}
