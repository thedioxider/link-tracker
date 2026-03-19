package backend.academy.linktracker.bot.api.dto;

import java.util.List;

public record ApiErrorResponse(
        String code, String description, String exceptionName, String exceptionMessage, List<String> stacktrace) {}
