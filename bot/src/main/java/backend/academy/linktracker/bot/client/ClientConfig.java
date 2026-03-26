package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.api.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import backend.academy.linktracker.bot.properties.ScrapperProperties;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.function.BiConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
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
    ScrapperClient scrapperClient(ScrapperProperties scrapperProperties) {
        RestClient restClient = baseClientBuilder(scrapperProperties.baseUrl(), (_, _) -> {})
                // TODO: handle different statuses returned by scrapper
                .defaultStatusHandler(HttpStatusCode::isError, ((request, response) -> {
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
                }))
                .build();
        return createClient(restClient, ScrapperClient.class);
    }
}
