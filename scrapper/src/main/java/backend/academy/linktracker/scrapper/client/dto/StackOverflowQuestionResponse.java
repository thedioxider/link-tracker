package backend.academy.linktracker.scrapper.client.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public record StackOverflowQuestionResponse(
        @JsonProperty("items") List<Question> questions,
        @JsonProperty("has_more") boolean hasMore,
        @JsonProperty("quota_max") int limit,
        @JsonProperty("quota_remaining") int remaining) {

    public record Question(
            @JsonProperty("question_id") long id,
            @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT) @JsonProperty("last_activity_date")
                    Instant lastActivityDate,
            String title) {}
}
