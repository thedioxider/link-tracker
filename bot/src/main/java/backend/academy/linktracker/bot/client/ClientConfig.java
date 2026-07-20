package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.api.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import backend.academy.linktracker.bot.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.grpc.LinksServiceGrpc;
import backend.academy.linktracker.scrapper.grpc.TgChatServiceGrpc;
import io.grpc.ManagedChannelBuilder;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.function.BiConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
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
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ClientConfig {
    private final ObjectMapper objectMapper;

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
    @ConditionalOnExpression("'${app.transport}' != 'grpc'")
    ScrapperClient scrapperRestClient(ScrapperProperties scrapperProperties) {
        RestClient restClient = baseClientBuilder(scrapperProperties.baseUrl(), (_, _) -> {})
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    ApiErrorResponse errorResponse = objectMapper.readValue(response.getBody(), ApiErrorResponse.class);
                    var scrapperUpdateError = new ScrapperUpdateError(errorResponse);
                    log.atError()
                            .addKeyValue("response.code", scrapperUpdateError.getCode())
                            .addKeyValue("response.message", scrapperUpdateError.getDescription())
                            .addKeyValue("error.name", scrapperUpdateError.getExceptionName())
                            .addKeyValue("error.message", scrapperUpdateError.getExceptionMessage())
                            .addKeyValue("error.stacktrace", scrapperUpdateError.getExceptionStackTrace())
                            .log(scrapperUpdateError.getMessage());
                    throw scrapperUpdateError;
                })
                .build();
        return createClient(restClient, ScrapperClient.class);
    }

    @Bean
    @ConditionalOnProperty(name = "app.transport", havingValue = "grpc")
    ScrapperClient scrapperGrpcClient(ScrapperProperties scrapperProperties) {
        URI uri = URI.create(scrapperProperties.baseUrl());
        var channel = ManagedChannelBuilder.forAddress(uri.getHost(), uri.getPort())
                .usePlaintext()
                .build();
        return new ScrapperGrpcClient(
                TgChatServiceGrpc.newBlockingStub(channel), LinksServiceGrpc.newBlockingStub(channel));
    }
}
