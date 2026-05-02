package backend.academy.linktracker.scrapper.data.model;

import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.net.URI;
import java.time.Instant;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClientException;

public sealed interface StackOverflowLink extends ParsedLink {
    @JsonTypeName("stackoverflow")
    record State(long lastAnswerId, long lastCommentId) implements LinkState {}

    // TODO: bulk StackOverflow link fetch
    @Slf4j
    record Question(long id) implements StackOverflowLink {
        @Override
        public Optional<Instant> fetchLastUpdate(LinkFetchClientRegistry clientRegistry)
                throws LinkFetchError, RestClientException {
            StackOverflowClient client = clientRegistry.get(StackOverflowClient.class);
            var response = client.getQuestion(id);
            log.atDebug()
                    .addKeyValue("rateLimit.limit", response.limit())
                    .addKeyValue("rateLimit.remaining", response.remaining())
                    .log("StackOverflow rate limit status");
            if (response.questions().isEmpty()) return Optional.empty();
            var question = response.questions().getFirst();
            return Optional.of(question.lastActivityDate());
        }
    }

    static Optional<StackOverflowLink> parse(URI url) {
        String[] path = url.getPath().split("/");
        if (path.length >= 3 && path[1].equalsIgnoreCase("questions")) {
            try {
                return Optional.of(new Question(Long.parseLong(path[2])));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
}
