package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;
import org.springframework.stereotype.Component;

@Component
public class HelpChatCommand implements ChatCommand {
    @Override
    public String name() {
        return "help";
    }

    @Override
    public String description() {
        return "Показать доступные команды";
    }

    @Override
    public void handle(String body, Message message) {}
}
