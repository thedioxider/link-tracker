package backend.academy.linktracker.scrapper.data;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.data.model.ChatDTO;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import java.time.Instant;
import java.util.List;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
abstract class AbstractRepositoryTest implements WithAssertions {
    @Autowired
    ChatRepository chatRepository;

    @Autowired
    LinkRepository linkRepository;

    @Autowired
    SubscriptionRepository subscriptionRepository;

    // ChatRepository

    @Test
    void saveChat_returnsChat() {
        long chatId = uniqueChatId();
        assertThat(chatRepository.save(chatId))
                .isPresent()
                .get()
                .extracting(ChatDTO::chatId)
                .isEqualTo(chatId);
    }

    @Test
    void saveChat_duplicate_returnsEmpty() {
        long chatId = uniqueChatId();
        chatRepository.save(chatId);
        assertThat(chatRepository.save(chatId)).isEmpty();
    }

    @Test
    void findChat_exists() {
        long chatId = uniqueChatId();
        chatRepository.save(chatId);
        assertThat(chatRepository.findByChatId(chatId)).isPresent();
    }

    @Test
    void findChat_notExists_returnsEmpty() {
        assertThat(chatRepository.findByChatId(-1)).isEmpty();
    }

    @Test
    void deleteChat_exists_returnsDeleted() {
        long chatId = uniqueChatId();
        chatRepository.save(chatId);
        assertThat(chatRepository.deleteByChatId(chatId)).isPresent();
        assertThat(chatRepository.existsByChatId(chatId)).isFalse();
    }

    @Test
    void deleteChat_notExists_returnsEmpty() {
        assertThat(chatRepository.deleteByChatId(-1)).isEmpty();
    }

    // LinkRepository

    @Test
    void saveLink_returnsLink() {
        LinkDTO link = linkRepository.save("https://github.com/test/save-link");
        assertThat(link.url()).isEqualTo("https://github.com/test/save-link");
        assertThat(link.lastCheckedAt()).isNull();
    }

    @Test
    void saveLink_duplicate_returnsSame() {
        String url = "https://github.com/test/dup-link";
        linkRepository.save(url);
        LinkDTO second = linkRepository.save(url);
        assertThat(second.url()).isEqualTo(url);
    }

    @Test
    void findLink_exists() {
        String url = "https://github.com/test/find-link";
        linkRepository.save(url);
        assertThat(linkRepository.findByUrl(url)).isPresent();
    }

    @Test
    void deleteLink_exists_returnsDeleted() {
        String url = "https://github.com/test/del-link";
        linkRepository.save(url);
        assertThat(linkRepository.deleteByUrl(url)).isPresent();
        assertThat(linkRepository.findByUrl(url)).isEmpty();
    }

    @Test
    void findAllUrls_containsSaved() {
        String url = "https://github.com/test/all-urls";
        linkRepository.save(url);
        assertThat(linkRepository.findAllUrls()).contains(url);
    }

    @Test
    void updateLastCheckedIfNewer_updatesWhenNewer() {
        String url = "https://github.com/test/update-link";
        linkRepository.save(url);
        Instant first = Instant.parse("2026-01-01T00:00:00Z");
        Instant second = Instant.parse("2026-01-02T00:00:00Z");

        assertThat(linkRepository.updateLastCheckedIfNewer(url, first)).isTrue();
        assertThat(linkRepository.updateLastCheckedIfNewer(url, second)).isTrue();
        assertThat(linkRepository.findByUrl(url).orElseThrow().lastCheckedAt()).isEqualTo(second);
    }

    @Test
    void updateLastCheckedIfNewer_skipsWhenOlder() {
        String url = "https://github.com/test/skip-link";
        linkRepository.save(url);
        Instant newer = Instant.parse("2026-01-02T00:00:00Z");
        Instant older = Instant.parse("2026-01-01T00:00:00Z");

        linkRepository.updateLastCheckedIfNewer(url, newer);
        assertThat(linkRepository.updateLastCheckedIfNewer(url, older)).isFalse();
        assertThat(linkRepository.findByUrl(url).orElseThrow().lastCheckedAt()).isEqualTo(newer);
    }

    // SubscriptionRepository

    @Test
    void saveSubscription_returnsSubscription() {
        long chatId = uniqueChatId();
        String url = "https://github.com/test/sub-" + chatId;
        chatRepository.save(chatId);
        linkRepository.save(url);

        assertThat(subscriptionRepository.save(chatId, url, List.of("tag1"), List.of("filter1")))
                .isPresent()
                .get()
                .satisfies(sub -> {
                    assertThat(sub.chat().chatId()).isEqualTo(chatId);
                    assertThat(sub.link().url()).isEqualTo(url);
                    assertThat(sub.tags()).containsExactly("tag1");
                    assertThat(sub.filters()).containsExactly("filter1");
                });
    }

    @Test
    void saveSubscription_duplicate_returnsEmpty() {
        long chatId = uniqueChatId();
        String url = "https://github.com/test/dup-sub-" + chatId;
        chatRepository.save(chatId);
        linkRepository.save(url);

        subscriptionRepository.save(chatId, url, List.of(), List.of());
        assertThat(subscriptionRepository.save(chatId, url, List.of(), List.of()))
                .isEmpty();
    }

    @Test
    void deleteSubscription_exists_returnsDeleted() {
        long chatId = uniqueChatId();
        String url = "https://github.com/test/del-sub-" + chatId;
        chatRepository.save(chatId);
        linkRepository.save(url);
        subscriptionRepository.save(chatId, url, List.of(), List.of());

        assertThat(subscriptionRepository.deleteByChatIdAndUrl(chatId, url)).isPresent();
        assertThat(subscriptionRepository.existsByChatIdAndUrl(chatId, url)).isFalse();
    }

    @Test
    void deleteSubscription_notExists_returnsEmpty() {
        long chatId = uniqueChatId();
        chatRepository.save(chatId);
        assertThat(subscriptionRepository.deleteByChatIdAndUrl(chatId, "https://nonexistent.com"))
                .isEmpty();
    }

    @Test
    void findAllByChatId_returnsSubscriptions() {
        long chatId = uniqueChatId();
        chatRepository.save(chatId);
        String url1 = "https://github.com/test/list1-" + chatId;
        String url2 = "https://github.com/test/list2-" + chatId;
        linkRepository.save(url1);
        linkRepository.save(url2);
        subscriptionRepository.save(chatId, url1, List.of(), List.of());
        subscriptionRepository.save(chatId, url2, List.of(), List.of());

        List<SubscriptionDTO> subs = subscriptionRepository.findAllByChatId(chatId);
        assertThat(subs).hasSize(2);
        assertThat(subs).extracting(s -> s.link().url()).containsExactlyInAnyOrder(url1, url2);
    }

    @Test
    void findChatIdsByUrl_returnsSubscribers() {
        long chat1 = uniqueChatId();
        long chat2 = uniqueChatId();
        String url = "https://github.com/test/subscribers-" + chat1;
        chatRepository.save(chat1);
        chatRepository.save(chat2);
        linkRepository.save(url);
        subscriptionRepository.save(chat1, url, List.of(), List.of());
        subscriptionRepository.save(chat2, url, List.of(), List.of());

        assertThat(subscriptionRepository.findChatIdsByUrl(url)).containsExactlyInAnyOrder(chat1, chat2);
    }

    private static long chatIdCounter = 10000;

    private static synchronized long uniqueChatId() {
        return chatIdCounter++;
    }
}
