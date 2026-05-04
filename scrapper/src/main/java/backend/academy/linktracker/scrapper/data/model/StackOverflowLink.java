package backend.academy.linktracker.scrapper.data.model;

import backend.academy.linktracker.scrapper.client.LinkFetchClientRegistry;
import backend.academy.linktracker.scrapper.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.client.dto.StackOverflowAnswerResponse.Answer;
import backend.academy.linktracker.scrapper.exception.LinkFetchError;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

public sealed interface StackOverflowLink extends ParsedLink {
    record State(long lastAnswerId, long lastCommentId) implements LinkState {}

    // TODO: bulk StackOverflow link fetch — batch question IDs into one /questions/{ids} call
    @Slf4j
    record Question(long id) implements StackOverflowLink {
        @Override
        public List<ParsedLink.LinkUpdateContent> fetchLastUpdate(
                LinkFetchClientRegistry clientRegistry, Instant lastCheckedAt, @Nullable LinkState state)
                throws LinkFetchError, RestClientException {
            StackOverflowClient client = clientRegistry.get(StackOverflowClient.class);

            var questionResponse = client.getQuestion(id);
            log.atDebug()
                    .addKeyValue("rateLimit.limit", questionResponse.limit())
                    .addKeyValue("rateLimit.remaining", questionResponse.remaining())
                    .log("StackOverflow rate limit status");
            if (questionResponse.questions().isEmpty()) return List.of();
            String questionTitle = questionResponse.questions().getFirst().title();

            var allAnswers = client.getAnswers(id).answers();
            List<Answer> newAnswers = state instanceof State s
                    ? allAnswers.stream()
                            .filter(a -> a.answerId() > s.lastAnswerId())
                            .toList()
                    : allAnswers;

            if (newAnswers.isEmpty()) return List.of();

            long newLastAnswerId =
                    newAnswers.stream().mapToLong(Answer::answerId).max().orElseThrow();
            State newState = new State(newLastAnswerId, 0L);

            return newAnswers.stream()
                    .map(a -> new ParsedLink.LinkUpdateContent(newState, describe(a, questionTitle)))
                    .toList();
        }

        private static String describe(Answer answer, String questionTitle) {
            String stripped = answer.body() != null ? answer.body().replaceAll("<[^>]*>", "") : "";
            String preview = stripped.substring(0, Math.min(200, stripped.length()));
            return "New answer to \"<b>%s</b>\"\nby <i>%s</i> at %s\n\n%s"
                    .formatted(
                            HtmlUtils.htmlEscape(questionTitle),
                            HtmlUtils.htmlEscape(answer.owner().displayName()),
                            ParsedLink.TIMESTAMP_FMT.format(answer.creationDate()),
                            preview);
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
