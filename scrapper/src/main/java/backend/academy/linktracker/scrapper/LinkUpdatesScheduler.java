package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.data.LinkService;
import backend.academy.linktracker.scrapper.data.model.LinkDTO;
import backend.academy.linktracker.scrapper.data.model.ParsedLink;
import backend.academy.linktracker.scrapper.exception.BotUpdateError;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import backend.academy.linktracker.scrapper.properties.SchedulerProperties;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
public class LinkUpdatesScheduler {
    private final LinkService linkService;
    private final LinkFetchClientRegistry clientRegistry;
    private final NotificationSender notificationSender;
    private final SchedulerProperties schedulerProperties;
    private final ExecutorService executor;

    public LinkUpdatesScheduler(
            LinkService linkService,
            LinkFetchClientRegistry clientRegistry,
            NotificationSender notificationSender,
            SchedulerProperties schedulerProperties) {
        this.linkService = linkService;
        this.clientRegistry = clientRegistry;
        this.notificationSender = notificationSender;
        this.schedulerProperties = schedulerProperties;
        this.executor = Executors.newFixedThreadPool(schedulerProperties.threadPoolSize());
    }

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    void checkLinksForUpdates() {
        Pageable page = PageRequest.of(0, schedulerProperties.batchSize());
        Slice<LinkDTO> batch;
        var errorCounts = new ConcurrentHashMap<String, AtomicInteger>();
        do {
            batch = linkService.findTrackedLinksBatch(page);
            var futures = batch.getContent().stream()
                    .map(link -> CompletableFuture.runAsync(() -> checkLink(link, errorCounts), executor))
                    .toArray(CompletableFuture[]::new);
            CompletableFuture.allOf(futures).join();
            page = batch.nextPageable();
        } while (batch.hasNext());
        if (!errorCounts.isEmpty()) {
            log.atWarn().addKeyValue("errors", errorCounts).log("Some links could not be fetched");
        }
    }

    private void checkLink(LinkDTO link, Map<String, AtomicInteger> errorCounts) {
        var parsed = ParsedLink.parse(link.url());
        if (parsed.isEmpty()) return;

        try {
            if (link.lastCheckedAt() == null) {
                initializeLink(link, parsed.orElseThrow());
            } else {
                pollLink(link, parsed.orElseThrow());
            }
        } catch (LinkFetchError | RestClientException e) {
            errorCounts.computeIfAbsent(errorKey(e), _ -> new AtomicInteger()).incrementAndGet();
        }
    }

    private static String errorKey(Exception e) {
        return e instanceof HttpStatusCodeException http
                ? String.valueOf(http.getStatusCode().value())
                : e.getClass().getSimpleName();
    }

    private void initializeLink(LinkDTO link, ParsedLink parsedLink) {
        var updates = parsedLink.fetchLastUpdate(clientRegistry, Instant.EPOCH, null);
        var initState = updates.isEmpty() ? null : updates.getLast().newState();
        linkService.updateLinkState(link.url(), Instant.now(), initState);
    }

    private void pollLink(LinkDTO link, ParsedLink parsedLink) {
        var updates = parsedLink.fetchLastUpdate(clientRegistry, link.lastCheckedAt(), link.state());
        var newState = updates.isEmpty() ? link.state() : updates.getLast().newState();
        linkService.updateLinkState(link.url(), Instant.now(), newState);

        if (!updates.isEmpty()) {
            List<Long> chatIds = linkService.findSubscriberChatIds(link.url());
            URI url = URI.create(link.url());
            updates.forEach(update -> sendUpdate(url, update.description(), chatIds));
        }
    }

    private void sendUpdate(URI url, String description, List<Long> chatIds) {
        try {
            notificationSender.sendLinkUpdate(url, description, chatIds);
        } catch (BotUpdateError e) {
            log.atWarn().addKeyValue("url", url).log(e.getMessage());
        }
    }
}
