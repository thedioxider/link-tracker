package backend.academy.linktracker.scrapper.api.dto;

import backend.academy.linktracker.scrapper.data.model.Link;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.hibernate.validator.constraints.URL;

public record LinkResponse(long id, @NotBlank @URL String url, List<String> tags, List<String> filters) {
    public static LinkResponse from(Link link) {
        return new LinkResponse(link.id(), link.url(), link.tags(), link.filters());
    }
}
