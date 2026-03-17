package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramMessageSender;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HelpChatCommand implements ChatCommand {
    private final TelegramMessageSender messageSender;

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
        messageSender.send(new SendMessage(chatId, """
            <i>* Здесь будет список команд *</i>
            """).parseMode(ParseMode.HTML));
    }
}
