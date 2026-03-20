package backend.academy.linktracker.scrapper.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record GitHubRepoResponse(
        long id,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("updated_at") Instant updatedAt) {}
