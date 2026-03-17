package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HelpChatCommand implements ChatCommand {
    private final TelegramBot bot;

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String description() {
        return "Показать доступные команды";
    }

    @Override
    public void handle(String body, @NonNull Message message) {}
}
