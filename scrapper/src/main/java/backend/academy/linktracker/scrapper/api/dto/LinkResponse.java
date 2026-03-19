package backend.academy.linktracker.scrapper.api.dto;

import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;

public record LinkResponse(long id, @NotNull URI url, List<String> tags, List<String> filters) {}
