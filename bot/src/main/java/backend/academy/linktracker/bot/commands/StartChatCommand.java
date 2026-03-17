package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramMessageSender;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartChatCommand implements ChatCommand {
    private final TelegramMessageSender messageSender;

    @Override
    public String name() {
        return "start";
    }

    @Override
    public String description() {
        return "Начать работу бота";
    }

    @Override
    public void handle(String body, @NonNull Message message) {
        long chatId = message.chat().id();
        messageSender.send(new SendMessage(chatId, """
            Добро пожаловать!
            Скоро здесь будет что-то интересное 👀

            Список команд: /help
            Узнать больше: /info
            """));
    }
}
