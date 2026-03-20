package backend.academy.linktracker.scrapper.client.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record StackOverflowQuestion(
        @JsonProperty("question_id") long id,

        @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT) @JsonProperty("last_activity_date")
        Instant lastActivityDate,

        String title) {}
