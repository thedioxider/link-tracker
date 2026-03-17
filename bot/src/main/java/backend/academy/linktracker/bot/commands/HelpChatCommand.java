package backend.academy.linktracker.bot.commands;

import org.springframework.stereotype.Component;

@Component
public class HelpChatCommand implements ChatCommand {
    @Override
    public String command() {
        return "/help";
    }

    @Override
    public String description() {
        return "Показать доступные команды";
    }

    @Override
    public void action(String body) {}
}
