package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;

import backend.academy.linktracker.scrapper.data.ChatService;
import backend.academy.linktracker.scrapper.data.LinkService;
import backend.academy.linktracker.scrapper.kafka.KafkaNotificationSender;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(
        properties = {
            "app.transport=kafka",
            "app.kafka.topic-name=link-updates-test",
            "app.kafka.partitions=1",
            "app.kafka.replicas=1",
            "app.kafka.min-in-sync-replicas=1"
        })
@Import({TestcontainersConfiguration.class, ScrapperKafkaIntegrationTest.KafkaConfig.class})
@ActiveProfiles("test")
@EnableWireMock
class ScrapperKafkaIntegrationTest implements WithAssertions {

    @TestConfiguration(proxyBeanMethods = false)
    static class KafkaConfig {
        @Bean
        KafkaContainer kafkaContainer() {
            return new KafkaContainer(DockerImageName.parse("apache/kafka-native:4.0.2"));
        }

        @Bean
        DynamicPropertyRegistrar kafkaProperties(KafkaContainer kafkaContainer) {
            return registry -> registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
        }
    }

    @Autowired
    KafkaContainer kafka;

    @Autowired
    NotificationSender notificationSender;

    @Autowired
    LinkUpdatesScheduler scheduler;

    @Autowired
    ChatService chatService;

    @Autowired
    LinkService linkService;

    @Test
    void kafkaTransport_wiresKafkaNotificationSender() {
        assertThat(notificationSender).isInstanceOf(KafkaNotificationSender.class);
    }

    @Test
    void kafkaTransport_publishesLinkUpdateToTopic() {
        long chatId = 800;
        if (!chatService.exists(chatId)) {
            chatService.register(chatId);
        }
        linkService.track(chatId, "https://github.com/owner/repo", List.of(), List.of());

        stubGitHubIssues("[]");
        scheduler.checkLinksForUpdates();

        stubGitHubIssues("""
                [{"number": 1, "title": "Test issue", "body": "Issue body",
                  "user": {"login": "alice"}, "created_at": "2026-01-01T00:00:00Z"}]""");
        scheduler.checkLinksForUpdates();

        ConsumerRecord<String, String> record = pollFirstRecord("link-updates-test");
        assertThat(record.key()).isEqualTo("https://github.com/owner/repo");
        assertThat(record.value())
                .contains("\"url\":\"https://github.com/owner/repo\"")
                .contains(String.valueOf(chatId));
    }

    private void stubGitHubIssues(String body) {
        stubFor(get(urlPathEqualTo("/repos/owner/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));
    }

    private ConsumerRecord<String, String> pollFirstRecord(String topic) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        List<ConsumerRecord<String, String>> received = new ArrayList<>();
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                        props, new StringDeserializer(), new StringDeserializer())
                .createConsumer()) {
            consumer.subscribe(List.of(topic));
            await().atMost(10, SECONDS).untilAsserted(() -> {
                consumer.poll(Duration.ofMillis(200)).forEach(received::add);
                assertThat(received).isNotEmpty();
            });
        }
        return received.getFirst();
    }
}
