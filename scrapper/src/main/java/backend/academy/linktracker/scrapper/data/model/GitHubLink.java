package backend.academy.linktracker.scrapper.data.model;

import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.client.dto.GitHubIssueItem;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

public sealed interface GitHubLink extends ParsedLink {
    record State(long lastSeenNumber) implements LinkState {}

    record Repo(String owner, String repo) implements GitHubLink {
        @Override
        public List<ParsedLink.LinkUpdateContent> fetchLastUpdate(
                LinkFetchClientRegistry clientRegistry, Instant lastCheckedAt, @Nullable LinkState state)
                throws LinkFetchError, RestClientException {
            GitHubClient client = clientRegistry.get(GitHubClient.class);
            var allItems = client.getIssues(owner, repo, lastCheckedAt);
            List<GitHubIssueItem> newItems = state instanceof State s
                    ? allItems.stream()
                            .filter(i -> i.number() > s.lastSeenNumber())
                            .toList()
                    : allItems;

            if (newItems.isEmpty()) return List.of();

            long newLastSeen =
                    newItems.stream().mapToLong(GitHubIssueItem::number).max().orElseThrow();
            State newState = new State(newLastSeen);

            return newItems.stream()
                    .map(item -> new ParsedLink.LinkUpdateContent(newState, describe(item)))
                    .toList();
        }

        private static String describe(GitHubIssueItem item) {
            String type = item.isPullRequest() ? "PR" : "Issue";
            String preview = item.body() != null
                    ? item.body().substring(0, Math.min(200, item.body().length()))
                    : "";
            return "%s #%d: <b>%s</b>\nby <i>%s</i> at %s\n\n%s"
                    .formatted(
                            type,
                            item.number(),
                            HtmlUtils.htmlEscape(item.title()),
                            HtmlUtils.htmlEscape(item.user().login()),
                            ParsedLink.TIMESTAMP_FMT.format(item.createdAt()),
                            preview);
        }
    }

    static Optional<GitHubLink> parse(URI url) {
        String[] path = url.getPath().split("/");
        if (path.length >= 3) {
            return Optional.of(new Repo(path[1], path[2]));
        }
        return Optional.empty();
    }
}
