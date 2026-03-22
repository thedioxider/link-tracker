package backend.academy.linktracker.scrapper.data.model;

import java.net.URI;
import java.util.Optional;

public sealed interface StackOverflowLink extends ParsedLink {
    record Question(long id) implements StackOverflowLink {}

    static Optional<StackOverflowLink> parse(URI url) {
        String[] path = url.getPath().split("/");
        if (path.length >= 3 && path[1].equalsIgnoreCase("questions")) {
            try {
                return Optional.of(new Question(Long.parseLong(path[2])));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }
}
