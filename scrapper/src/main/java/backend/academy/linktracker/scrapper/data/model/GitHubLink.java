package backend.academy.linktracker.scrapper.data.model;

import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.net.URI;
import java.time.Instant;
import java.util.Optional;
import org.springframework.web.client.RestClientException;

public sealed interface GitHubLink extends ParsedLink {
    @JsonTypeName("github")
    record State(long lastIssueNumber, long lastPrNumber) implements LinkState {}

    record Repo(String owner, String repo) implements GitHubLink {
        @Override
        public Optional<Instant> fetchLastUpdate(LinkFetchClientRegistry clientRegistry)
                throws LinkFetchError, RestClientException {
            GitHubClient client = clientRegistry.get(GitHubClient.class);
            var response = client.getRepo(owner, repo);
            return Optional.of(response.updatedAt());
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
