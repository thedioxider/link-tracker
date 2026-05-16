package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.client.BotClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationSenderConfig {

    @Bean
    @ConditionalOnBean(BotClient.class)
    NotificationSender botNotificationSender(BotClient botClient) {
        return new BotNotificationSender(botClient);
    }
}
