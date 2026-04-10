package backend.academy.linktracker.bot.commands;

import org.springframework.stereotype.Component;

@Component
public final class TrackChatCommand implements StatefulChatCommand {
    @Override
    public String name() {
        return "track";
    }

    @Override
    public String description() {
        return "Отслеживать новую ссылку";
    }
}
