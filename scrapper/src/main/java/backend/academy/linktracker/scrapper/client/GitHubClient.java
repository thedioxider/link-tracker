package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.dto.GitHubIssueItem;
import backend.academy.linktracker.scrapper.client.dto.GitHubRepoResponse;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface GitHubClient extends LinkFetchClient {
    @GetExchange("/repos/{owner}/{repo}")
    GitHubRepoResponse getRepo(@PathVariable String owner, @PathVariable String repo);

    @GetExchange("/repos/{owner}/{repo}/issues?sort=created&direction=desc&per_page=25")
    List<GitHubIssueItem> getIssues(
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam @Nullable Instant since);
}
