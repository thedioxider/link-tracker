package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.client.dto.GitHubRepoResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface GitHubClient extends LinkFetchClient {
    @GetExchange("/repos/{owner}/{repo}")
    GitHubRepoResponse getRepo(@PathVariable String owner, @PathVariable String repo);
}
