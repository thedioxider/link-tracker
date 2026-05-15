package backend.academy.linktracker.scrapper.client.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record StackOverflowAnswerResponse(
        @JsonProperty("items") List<Answer> answers,
        @JsonProperty("has_more") boolean hasMore,
        @JsonProperty("quota_max") int limit,
        @JsonProperty("quota_remaining") int remaining) {

    public record Answer(
            @JsonProperty("answer_id") long answerId,
            Owner owner,

            @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT) @JsonProperty("creation_date")
            Instant creationDate,

            @Nullable String body) {

        public record Owner(@JsonProperty("display_name") String displayName) {}
    }
}
