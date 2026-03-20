package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.exception.GitHubFetchError;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.net.http.HttpClient;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Slf4j
@Configuration
public class ClientConfig {
    @Bean
    GitHubClient gitHubClient(GithubProperties githubProperties) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        RestClient restClient = RestClient.builder()
                .baseUrl(githubProperties.getBaseUrl())
                .requestFactory(requestFactory)
                .defaultHeader("X-GitHub-Api-Version", "2026-03-10")
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("Authorization", "Bearer " + githubProperties.getToken())
                .requestInterceptor(((request, body, execution) -> {
                    var response = execution.execute(request, body);
                    if (!response.getStatusCode().isError()) {
                        String remaining = response.getHeaders().getFirst("X-RateLimit-Remaining");
                        String limit = response.getHeaders().getFirst("X-RateLimit-Limit");
                        String reset = response.getHeaders().getFirst("X-RateLimit-Reset");
                        log.atDebug()
                                .addKeyValue("rateLimit.limit", limit)
                                .addKeyValue("rateLimit.remaining", remaining)
                                .addKeyValue("rateLimit.reset", reset)
                                .addKeyValue("url", request.getURI())
                                .addKeyValue("method", request.getMethod())
                                .addKeyValue(
                                        "response.code",
                                        response.getStatusCode().toString())
                                .addKeyValue("response.message", response.getStatusText())
                                .log("GitHub fetched successfully");
                    }
                    return response;
                }))
                .defaultStatusHandler(HttpStatusCode::isError, ((request, response) -> {
                    log.atError()
                            .addKeyValue(
                                    "response.code", response.getStatusCode().toString())
                            .addKeyValue("response.message", response.getStatusText())
                            .log("Github fetch error");
                    throw new GitHubFetchError(request.getURI().toString(), response.getStatusCode());
                }))
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(GitHubClient.class);
    }
}
