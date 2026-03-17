package backend.academy.linktracker.bot.commands;

import org.springframework.stereotype.Component;

@Component
public class StartChatCommand implements ChatCommand {
    @Override
    public String command() {
        return "/start";
    }

    @Override
    public String description() {
        return "Начать работу бота";
    }

    @Override
    public void action(String body) {}
}
