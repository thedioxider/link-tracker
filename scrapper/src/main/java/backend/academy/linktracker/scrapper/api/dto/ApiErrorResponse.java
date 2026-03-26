package backend.academy.linktracker.scrapper.api.dto;

import java.util.List;

public record ApiErrorResponse(
        int code, String description, String exceptionName, String exceptionMessage, List<String> stacktrace) {}
