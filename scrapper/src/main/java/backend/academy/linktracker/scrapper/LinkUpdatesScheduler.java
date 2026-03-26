package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.client.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.model.GitHubLink;
import backend.academy.linktracker.scrapper.data.model.Link;
import backend.academy.linktracker.scrapper.data.model.ParsedLink;
import backend.academy.linktracker.scrapper.data.model.StackOverflowLink;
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
    private final LinkRepository linkRepository;
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    void checkLinksForUpdates() {
        Set<String> urls = linkRepository.findTrackedUrls();
        Map<String, Map<Long, Link>> linksByUrls = linkRepository.findLinksByUrls();
        Stream<Map.Entry<String, ParsedLink>> parsedLinks = urls.stream()
                .map(url -> Map.entry(url, ParsedLink.parse(url)))
                .filter(e -> e.getValue().isPresent())
                .map(e -> Map.entry(e.getKey(), e.getValue().orElseThrow()));

        parsedLinks.forEach(e -> {
            Map<Long, Link> chatLinks = linksByUrls.get(e.getKey());
            try {
                switch (e.getValue()) {
                    case GitHubLink.Repo(var owner, var repo) -> {
                        var response = gitHubClient.getRepo(owner, repo);
                        urlUpdated(response.updatedAt(), e.getKey(), chatLinks);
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
                        urlUpdated(question.lastActivityDate(), e.getKey(), chatLinks);
                    }
                }
            } catch (LinkFetchError | RestClientException exception) {
                log.atWarn().addKeyValue("url", e.getKey()).log(exception.getMessage());
            }
        });
    }

    void urlUpdated(Instant updateTime, String url, Map<Long, Link> chatLinks) {
        if (!linkRepository.updateUrl(url, updateTime)) return;
        try {
            botClient.sendLinkUpdate(new LinkUpdate(
                    // why do we even need to pass id to the bot? id of what is it?
                    0, URI.create(url), "Some activity happened", List.copyOf(chatLinks.keySet())));
        } catch (BotUpdateError e) {
            log.atWarn().addKeyValue("url", url).log(e.getMessage());
        }
    }
}
