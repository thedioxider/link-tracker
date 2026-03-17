package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;
import org.springframework.stereotype.Component;

@Component
public class StartChatCommand implements ChatCommand {
    @Override
    public String name() {
        return "start";
    }

    @Override
    public String description() {
        return "Начать работу бота";
    }

    @Override
    public void handle(String body, Message message) {}
}
