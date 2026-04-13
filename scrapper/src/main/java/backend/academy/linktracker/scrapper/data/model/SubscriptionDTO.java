package backend.academy.linktracker.scrapper.data.model;

import java.util.List;

public record SubscriptionDTO(ChatDTO chat, LinkDTO link, List<String> tags, List<String> filters) {}
