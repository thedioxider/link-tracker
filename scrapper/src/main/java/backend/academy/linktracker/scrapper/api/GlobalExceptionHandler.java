package backend.academy.linktracker.scrapper.api;

import backend.academy.linktracker.scrapper.api.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "backend.academy.linktracker.scrapper.api")
@Slf4j
public class GlobalExceptionHandler {
    private List<String> _mapStacktrace(StackTraceElement[] stackTraceElements) {
        return Arrays.stream(stackTraceElements)
                .map(StackTraceElement::toString)
                .toList();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        log.atWarn().log(e.getMessage());
        return ResponseEntity.badRequest()
                .body(new ApiErrorResponse(
                        String.valueOf(HttpStatus.BAD_REQUEST.value()),
                        "Invalid request format",
                        e.getClass().getName(),
                        e.getMessage(),
                        _mapStacktrace(e.getStackTrace())));
    }

    @ExceptionHandler(ChatException.class)
    public ResponseEntity<ApiErrorResponse> handleChatExceptions(ChatException e) {
        log.atWarn().addKeyValue("chatId", e.getChatId()).log(e.getMessage());
        HttpStatus status =
                switch (e) {
                    case ChatAlreadyExistsException _ -> HttpStatus.CONFLICT;
                    case ChatNotFoundException _ -> HttpStatus.NOT_FOUND;
                };
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(
                        String.valueOf(status.value()),
                        e.getMessage() + ": " + e.getChatId(),
                        e.getClass().getName(),
                        e.getMessage(),
                        _mapStacktrace(e.getStackTrace())));
    }

    @ExceptionHandler(LinkException.class)
    public ResponseEntity<ApiErrorResponse> handleLinkExceptions(LinkException e) {
        log.atWarn()
                .addKeyValue("chatId", e.getChatId())
                .addKeyValue("url", e.getUrl())
                .log(e.getMessage());
        HttpStatus status =
                switch (e) {
                    case LinkNotTrackedException _ -> HttpStatus.NOT_FOUND;
                    case LinkAlreadyTrackedException _ -> HttpStatus.CONFLICT;
                };
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(
                        String.valueOf(status.value()),
                        e.getMessage() + ": " + e.getUrl() + " in chat " + e.getChatId(),
                        e.getClass().getName(),
                        e.getMessage(),
                        _mapStacktrace(e.getStackTrace())));
    }
}
