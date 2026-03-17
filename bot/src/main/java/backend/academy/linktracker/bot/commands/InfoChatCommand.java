package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramMessageSender;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InfoChatCommand implements ChatCommand {
    private final TelegramMessageSender messageSender;

    @Override
    public String name() {
        return "info";
    }

    @Override
    public String description() {
        return "Узнать подробнее о боте";
    }

    @Override
    public void handle(String body, @NonNull Message message) {
        long chatId = message.chat().id();
        messageSender.send(new SendMessage(chatId, """
            🕊️ ~ Made by <a href="https://t.me/diomentia">Demetrius</a> with <b>&lt;3</b>
            """).parseMode(ParseMode.HTML));
    }
}
