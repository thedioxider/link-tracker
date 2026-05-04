package backend.academy.linktracker.scrapper.data.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = GitHubLink.State.class, name = "github"),
    @JsonSubTypes.Type(value = StackOverflowLink.State.class, name = "stackoverflow")
})
public interface LinkState {}
