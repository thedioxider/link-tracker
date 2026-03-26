package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.bot.grpc.UpdatesServiceGrpc;
import backend.academy.linktracker.scrapper.exception.BotUpdateError;
import backend.academy.linktracker.scrapper.exception.GitHubFetchError;
import backend.academy.linktracker.scrapper.exception.StackOverflowFetchError;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import io.grpc.ManagedChannelBuilder;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.function.BiConsumer;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Slf4j
@Configuration
public class ClientConfig {
    private RestClient.Builder baseClientBuilder(
            String baseUrl, @Nullable BiConsumer<HttpRequest, ClientHttpResponse> onSuccess) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .requestInterceptor((request, body, execution) -> {
                    var response = execution.execute(request, body);
                    if (!response.getStatusCode().isError()) {
                        log.atDebug()
                                .addKeyValue("url", request.getURI())
                                .addKeyValue("method", request.getMethod())
                                .addKeyValue(
                                        "response.code",
                                        response.getStatusCode().toString())
                                .addKeyValue("response.message", response.getStatusText())
                                .log("API fetched successfully");
                        if (onSuccess != null) {
                            onSuccess.accept(request, response);
                        }
                    }
                    return response;
                });
    }

    private <T> T createClient(RestClient restClient, Class<T> clientClass) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(clientClass);
    }

    @Bean
    GitHubClient gitHubClient(GithubProperties githubProperties) {
        RestClient restClient = baseClientBuilder(githubProperties.baseUrl(), (request, response) -> {
                    String remaining = response.getHeaders().getFirst("X-RateLimit-Remaining");
                    String limit = response.getHeaders().getFirst("X-RateLimit-Limit");
                    String reset = response.getHeaders().getFirst("X-RateLimit-Reset");
                    log.atDebug()
                            .addKeyValue("rateLimit.limit", limit)
                            .addKeyValue("rateLimit.remaining", remaining)
                            .addKeyValue("rateLimit.reset", reset)
                            .log("GitHub rate limit status");
                })
                .defaultHeader("X-GitHub-Api-Version", "2026-03-10")
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("Authorization", "Bearer " + githubProperties.token())
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    log.atError()
                            .addKeyValue(
                                    "response.code", response.getStatusCode().toString())
                            .addKeyValue("response.message", response.getStatusText())
                            .log("GitHub fetch error");
                    throw new GitHubFetchError(request.getURI().toString(), response.getStatusCode());
                })
                .build();
        return createClient(restClient, GitHubClient.class);
    }

    @Bean
    StackOverflowClient stackOverflowClient(StackoverflowProperties stackoverflowProperties) {
        RestClient restClient = baseClientBuilder(stackoverflowProperties.baseUrl(), null)
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    log.atError()
                            .addKeyValue(
                                    "response.code", response.getStatusCode().toString())
                            .addKeyValue("response.message", response.getStatusText())
                            .log("StackOverflow fetch error");
                    throw new StackOverflowFetchError(request.getURI().toString(), response.getStatusCode());
                })
                .defaultUriVariables(Map.of("site", "stackoverflow", "key", stackoverflowProperties.key()))
                .build();
        return createClient(restClient, StackOverflowClient.class);
    }

    @Bean
    @ConditionalOnProperty(name = "app.transport", havingValue = "rest", matchIfMissing = true)
    BotClient botRestClient(BotProperties botProperties) {
        RestClient restClient = baseClientBuilder(botProperties.baseUrl(), (_, _) -> {})
                .defaultStatusHandler(HttpStatusCode::isError, ((request, response) -> {
                    var botUpdateError = new BotUpdateError();
                    log.atError()
                            .addKeyValue(
                                    "response.code", response.getStatusCode().toString())
                            .addKeyValue("response.message", response.getStatusText())
                            .log(botUpdateError.getMessage());
                    throw botUpdateError;
                }))
                .build();
        return createClient(restClient, BotClient.class);
    }

    @Bean
    @ConditionalOnProperty(name = "app.transport", havingValue = "grpc")
    BotClient botGrpcClient(BotProperties botProperties) {
        URI uri = URI.create(botProperties.baseUrl());
        var channel = ManagedChannelBuilder.forAddress(uri.getHost(), uri.getPort())
                .usePlaintext()
                .build();
        var stub = UpdatesServiceGrpc.newBlockingStub(channel);
        return new BotGrpcClient(stub);
    }
}
