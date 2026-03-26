package backend.academy.linktracker.bot.client.dto;

import java.net.URI;
import java.util.List;

public record AddLinkRequest(URI url, List<String> tags, List<String> filters) {}
