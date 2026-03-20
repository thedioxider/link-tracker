package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatusCode;

public class StackOverflowFetchError extends LinkFetchError {
    public StackOverflowFetchError(String url, HttpStatusCode status) {
        super(url, status);
    }
}
