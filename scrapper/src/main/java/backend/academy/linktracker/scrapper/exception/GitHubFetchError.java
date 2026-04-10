package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatusCode;

public class GitHubFetchError extends LinkFetchError {
    public GitHubFetchError(String url, HttpStatusCode status) {
        super(url, status);
    }
}
