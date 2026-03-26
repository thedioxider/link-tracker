package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import org.springframework.stereotype.Component;

@Component
public record ChatContext(
        ChatCommandRegistry commandRegistry,
        ChatStateRepository stateRepository,
        TelegramLoggedBot loggedBot,
        ScrapperClient scrapperClient) {}
