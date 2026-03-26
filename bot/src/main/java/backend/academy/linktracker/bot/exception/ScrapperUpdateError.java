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
    private final List<String> stackTrace;

    public ScrapperUpdateError(ApiErrorResponse response) {
        super(response.code() + ": " + response.description());
        code = response.code();
        description = response.description();
        exceptionName = response.exceptionName();
        exceptionMessage = response.exceptionMessage();
        stackTrace = response.stacktrace();
    }
}
