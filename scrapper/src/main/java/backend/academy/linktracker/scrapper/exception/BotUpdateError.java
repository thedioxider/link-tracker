package backend.academy.linktracker.scrapper.exception;

public class BotUpdateError extends RuntimeException {
    public BotUpdateError() {
        super("Bot was not updated");
    }
}
