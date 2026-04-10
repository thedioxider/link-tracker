package backend.academy.linktracker.bot.commands;

import org.springframework.stereotype.Component;

@Component
public final class CancelChatCommand implements StatefulChatCommand {
    @Override
    public String name() {
        return "cancel";
    }

    @Override
    public String description() {
        return "Отменить текущую команду";
    }
}
