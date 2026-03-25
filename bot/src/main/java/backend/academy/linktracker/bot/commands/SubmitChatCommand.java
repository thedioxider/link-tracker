package backend.academy.linktracker.bot.commands;

import org.springframework.stereotype.Component;

@Component
public final class SubmitChatCommand implements StatefulChatCommand {
    @Override
    public boolean documented() {
        return false;
    }

    @Override
    public String name() {
        return "submit";
    }

    @Override
    public String description() {
        return "";
    }
}
