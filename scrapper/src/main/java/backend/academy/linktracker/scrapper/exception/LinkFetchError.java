package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatusCode;

public class LinkFetchError extends RuntimeException {
    public LinkFetchError(String url, HttpStatusCode status) {
        super(status.toString() + " Fetch failed: " + url);
    }
}
