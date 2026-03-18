package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HelpChatCommand implements ChatCommand {
    private final TelegramLoggedBot loggedBot;
    private final ObjectProvider<ChatCommandRegistry> commandRegistry;

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String description() {
        return "Показать доступные команды";
    }

    @Override
    public void handle(String body, @NonNull Message message) {
        long chatId = message.chat().id();
        String commandList = commandRegistry.getObject().getCommands().values().stream()
                .map(command ->
                        "<b>%s%s</b>\n    ~ %s".formatted(command.prefix(), command.name(), command.description()))
                .collect(Collectors.joining("\n"));
        loggedBot.sendMessage(new SendMessage(chatId, """
            <b>🧭 Доступные команды:</b>
            %s
            """.formatted(commandList)).parseMode(ParseMode.HTML));
    }
}
