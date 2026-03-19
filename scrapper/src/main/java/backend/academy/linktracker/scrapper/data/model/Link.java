package backend.academy.linktracker.scrapper.data.model;

import java.net.URI;
import java.util.List;

public record Link(long id, URI url, List<String> tags, List<String> filters) {}
