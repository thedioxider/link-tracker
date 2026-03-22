package backend.academy.linktracker.scrapper.data.model;

import java.net.URI;
import java.util.Optional;

public sealed interface GitHubLink extends ParsedLink {
    record Repo(String owner, String repo) implements GitHubLink {}

    static Optional<GitHubLink> parse(URI url) {
        String[] path = url.getPath().split("/");
        if (path.length >= 3) {
            return Optional.of(new Repo(path[1], path[2]));
        }
        return Optional.empty();
    }
}
