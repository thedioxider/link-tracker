package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartChatCommand implements StatelessChatCommand {
    private final TelegramLoggedBot loggedBot;

    @Override
    public String name() {
        return "start";
    }

    @Override
    public String description() {
        return "Начать работу бота";
    }

    @Override
    public void handle(@NonNull Message message) {
        long chatId = message.chat().id();
        loggedBot.sendMessage(new SendMessage(chatId, """
            <b>~ Добро пожаловать!</b>
            <i>Скоро здесь будет что-то интересное 👀</i>

            Список команд: <b>/help</b>
            Узнать больше: <b>/info</b>
            """).parseMode(ParseMode.HTML));
    }
}
