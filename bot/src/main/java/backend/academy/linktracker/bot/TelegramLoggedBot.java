package backend.academy.linktracker.bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import com.pengrad.telegrambot.response.SendResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramLoggedBot {
    private final TelegramBot bot;

    public boolean sendMessage(SendMessage request) {
        SendResponse response = bot.execute(request);
        if (response.isOk()) {
            log.atInfo()
                    .addKeyValue("text", response.message().text())
                    .addKeyValue("timestamp", response.message().date())
                    .log("Message is sent successfully");
            return true;
        }
        log.atError()
                .addKeyValue("response.code", response.errorCode())
                .addKeyValue("response.message", response.description())
                .log("Message was not sent");
        return false;
    }

    public boolean setMyCommands(SetMyCommands request) {
        BaseResponse response = bot.execute(request);
        if (response.isOk()) {
            log.atInfo().log("Commands are set successfully");
            return true;
        }
        log.atError()
                .addKeyValue("response.code", response.errorCode())
                .addKeyValue("response.message", response.description())
                .log("Setting commands failed");
        return false;
    }
}
