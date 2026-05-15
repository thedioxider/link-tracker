package backend.academy.linktracker.scrapper.data.model;

import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import java.net.URI;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.web.client.RestClientException;

public sealed interface ParsedLink permits GitHubLink, StackOverflowLink {
    DateTimeFormatter TIMESTAMP_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC);

    record LinkUpdateContent(LinkState newState, String description) {}

    static Optional<ParsedLink> parse(URI url) {
        if ("github.com".equalsIgnoreCase(url.getHost())) {
            return GitHubLink.parse(url).map(link -> (ParsedLink) link);
        } else if ("stackoverflow.com".equalsIgnoreCase(url.getHost())) {
            return StackOverflowLink.parse(url).map(link -> (ParsedLink) link);
        }
        return Optional.empty();
    }

    static Optional<ParsedLink> parse(String rawUrl) {
        try {
            URI url = URI.create(rawUrl);
            return parse(url);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    List<LinkUpdateContent> fetchLastUpdate(
            LinkFetchClientRegistry clientRegistry, Instant lastCheckedAt, @Nullable LinkState state)
            throws LinkFetchError, RestClientException;
}
