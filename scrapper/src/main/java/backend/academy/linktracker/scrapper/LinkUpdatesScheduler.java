package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.model.GitHubLink;
import backend.academy.linktracker.scrapper.data.model.ParsedLink;
import backend.academy.linktracker.scrapper.data.model.StackOverflowLink;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdatesScheduler {
    private final LinkRepository linkRepository;
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    void checkLinksForUpdates() {
        Map<String, Set<Long>> urlsWithChats = linkRepository.findTrackedUrlsWithChats();
        Stream<Map.Entry<String, ParsedLink>> parsedLinks = urlsWithChats.keySet().stream()
                .map(url -> Map.entry(url, ParsedLink.parse(url)))
                .filter(e -> e.getValue().isPresent())
                .map(e -> Map.entry(e.getKey(), e.getValue().get()));

        parsedLinks.forEach(e -> {
            Set<Long> chatIds = urlsWithChats.get(e.getKey());
            try {
                switch (e.getValue()) {
                    case GitHubLink.Repo(var owner, var repo) -> {
                        var response = gitHubClient.getRepo(owner, repo);
                        urlUpdated(e.getKey(), response.updatedAt(), chatIds);
                    }
                    // TODO: bulk StackOverflow link fetch
                    case StackOverflowLink.Question(var id) -> {
                        var response = stackOverflowClient.getQuestion(id);
                        log.atDebug()
                                .addKeyValue("rateLimit.limit", response.limit())
                                .addKeyValue("rateLimit.remaining", response.remaining())
                                .log("StackOverflow rate limit status");
                        if (response.questions().isEmpty()) return;
                        var question = response.questions().getFirst();
                        urlUpdated(e.getKey(), question.lastActivityDate(), chatIds);
                    }
                }
            } catch (LinkFetchError lfe) {
                log.atWarn().addKeyValue("url", e.getKey()).log(lfe.getMessage());
            }
        });
    }

    void urlUpdated(String url, Instant updateTime, Set<Long> chatIds) {
        if (updateTime == null) return;
        Optional<Instant> previousUpdateTime = linkRepository.getUrlLastChecked(url);
        if (previousUpdateTime.isEmpty()) {
            linkRepository.setUrlLastChecked(url, updateTime);
            return;
        }
        if (!updateTime.isAfter(previousUpdateTime.get())) return;
        // TODO: notify chats
        linkRepository.setUrlLastChecked(url, updateTime);
    }
}
