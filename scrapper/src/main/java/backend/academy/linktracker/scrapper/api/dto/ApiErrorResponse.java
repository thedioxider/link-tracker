package backend.academy.linktracker.scrapper.api.dto;

import java.util.List;

// TODO: unify common scrapper's and bot's DTOs
public record ApiErrorResponse(
        String code, String description, String exceptionName, String exceptionMessage, List<String> stacktrace) {}
