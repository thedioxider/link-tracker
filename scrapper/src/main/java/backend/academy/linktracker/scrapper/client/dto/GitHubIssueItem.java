package backend.academy.linktracker.scrapper.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record GitHubIssueItem(
        long number,
        String title,
        @Nullable String body,
        GitHubUser user,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("pull_request") @Nullable PullRequestRef pullRequest) {

    public boolean isPullRequest() {
        return pullRequest != null;
    }

    public record GitHubUser(String login) {}

    public record PullRequestRef(String url) {}
}
