package backend.academy.linktracker.bot.api;

import backend.academy.linktracker.bot.api.dto.ApiErrorResponse;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "backend.academy.linktracker.bot.api")
@Slf4j
public class GlobalExceptionHandler {
    private List<String> _mapStacktrace(StackTraceElement[] stackTraceElements) {
        return Arrays.stream(stackTraceElements)
                .map(StackTraceElement::toString)
                .toList();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        log.atError().setCause(e).log(e.getMessage());
        return ResponseEntity.badRequest()
                .body(new ApiErrorResponse(
                        HttpStatus.BAD_REQUEST.toString(),
                        "Invalid request format",
                        e.getClass().getName(),
                        e.getMessage(),
                        _mapStacktrace(e.getStackTrace())));
    }
}
