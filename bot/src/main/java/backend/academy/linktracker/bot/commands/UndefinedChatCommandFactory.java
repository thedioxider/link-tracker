package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UndefinedChatCommandFactory {
    private final TelegramLoggedBot loggedBot;

    public UndefinedChatCommand produce(String name) {
        return new UndefinedChatCommand(name, loggedBot);
    }
}
