package backend.academy.linktracker.scrapper.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record StackOverflowQuestionResponse(
        @JsonProperty("items") List<StackOverflowQuestion> questions,
        @JsonProperty("has_more") boolean hasMore,
        @JsonProperty("quota_max") int limit,
        @JsonProperty("quota_remaining") int remaining) {}
