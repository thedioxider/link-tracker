package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramMessageSender;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UndefinedChatCommandFactory {
    private final TelegramMessageSender messageSender;

    public UndefinedChatCommand produce(String name) {
        return new UndefinedChatCommand(name, messageSender);
    }
}
