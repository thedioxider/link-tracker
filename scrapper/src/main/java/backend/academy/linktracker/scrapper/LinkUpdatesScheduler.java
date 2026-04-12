package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.client.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.data.LinkService;
import backend.academy.linktracker.scrapper.data.model.ParsedLink;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import backend.academy.linktracker.scrapper.exception.BotUpdateError;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdatesScheduler {
    private final LinkService linkService;
    private final LinkFetchClientRegistry clientRegistry;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    void checkLinksForUpdates() {
        Set<String> urls = linkService.findTrackedUrls();
        Map<String, List<SubscriptionDTO>> subscriptionsByUrl = linkService.findSubscriptionsByUrl();
        Stream<Map.Entry<String, ParsedLink>> parsedLinks = urls.stream()
                .map(url -> Map.entry(url, ParsedLink.parse(url)))
                .filter(e -> e.getValue().isPresent())
                .map(e -> Map.entry(e.getKey(), e.getValue().orElseThrow()));

        parsedLinks.forEach(e -> {
            List<SubscriptionDTO> subscriptions = subscriptionsByUrl.get(e.getKey());
            try {
                e.getValue()
                        .fetchLastUpdate(clientRegistry)
                        .ifPresent(time -> urlUpdated(time, e.getKey(), subscriptions));
            } catch (LinkFetchError | RestClientException exception) {
                log.atWarn().addKeyValue("url", e.getKey()).log(exception.getMessage());
            }
        });
    }

    void urlUpdated(Instant updateTime, String url, List<SubscriptionDTO> subscriptions) {
        if (!linkService.updateUrl(url, updateTime)) return;
        List<Long> chatIds = subscriptions.stream()
                .map(s -> s.chat().chatId())
                .toList();
        try {
            botClient.sendLinkUpdate(new LinkUpdate(0, URI.create(url), "Some activity happened", chatIds));
        } catch (BotUpdateError e) {
            log.atWarn().addKeyValue("url", url).log(e.getMessage());
        }
    }
}