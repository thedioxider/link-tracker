package backend.academy.linktracker.bot.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.regex.Pattern;

public class Parsing {
    private Parsing() {}

    public static final Pattern TAG_PATTERN = Pattern.compile("^[\\w0-9_-]+$");

    public static Optional<URI> parseUrl(String s) {
        String normalized = s.contains("://") ? s : "https://" + s;
        try {
            URI uri = new URI(normalized);
            String scheme = uri.getScheme();
            if (scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    && uri.getHost() != null) {
                return Optional.of(uri);
            }
        } catch (URISyntaxException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }
}
