package backend.academy.linktracker.scrapper.client;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class LinkFetchClientRegistry {
    private final Map<Class<?>, LinkFetchClient> clients;

    public LinkFetchClientRegistry(List<LinkFetchClient> clients) {
        this.clients = clients.stream().collect(Collectors.toMap(Object::getClass, Function.identity()));
    }

    public <T extends LinkFetchClient> T get(Class<T> type) {
        return type.cast(Optional.ofNullable(clients.get(type))
                .orElseThrow(() -> new IllegalStateException("No client configured for " + type.getSimpleName())));
    }
}
