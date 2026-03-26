package backend.academy.linktracker.bot.exception;

public class ScrapperUpdateError extends RuntimeException {
    public ScrapperUpdateError() {
        super("Unable to connect to scrapper");
    }
}
