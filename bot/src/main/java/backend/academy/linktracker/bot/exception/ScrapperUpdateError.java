package backend.academy.linktracker.bot.exception;

import backend.academy.linktracker.bot.api.dto.ApiErrorResponse;
import java.util.List;
import lombok.Getter;

@Getter
public class ScrapperUpdateError extends RuntimeException {
    private final int code;
    private final String description;
    private final String exceptionName;
    private final String exceptionMessage;
    private final List<String> exceptionStackTrace;

    public ScrapperUpdateError(ApiErrorResponse response) {
        super(response.code() + ": " + response.description());
        int parsedCode;
        try {
            parsedCode = Integer.parseInt(response.code());
        } catch (NumberFormatException e) {
            parsedCode = 500;
        }
        code = parsedCode;
        description = response.description();
        exceptionName = response.exceptionName();
        exceptionMessage = response.exceptionMessage();
        exceptionStackTrace = response.stacktrace();
    }
}
