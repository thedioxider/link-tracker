package backend.academy.linktracker.scrapper;

import java.net.URI;
import java.util.List;

public interface NotificationSender {
    void sendLinkUpdate(URI url, String description, List<Long> chatIds);
}
