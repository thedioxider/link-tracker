package backend.academy.linktracker.bot.api;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import backend.academy.linktracker.bot.api.dto.LinkUpdate;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

@RestController
@RequestMapping("/updates")
@Slf4j
@RequiredArgsConstructor
public class UpdatesController {
    private final TelegramLoggedBot loggedBot;

    @PostMapping
    public ResponseEntity<Void> handleUpdate(@Valid @RequestBody LinkUpdate update) {
        log.atInfo().addKeyValue("update", update).log("Link update");
        String updateMessage =
                "Обновление: %s\n%s".formatted(HtmlUtils.htmlEscape(update.url().toString()), update.description());
        for (long chatId : update.tgChatIds()) {
            loggedBot.sendMessage(new SendMessage(chatId, updateMessage).parseMode(ParseMode.HTML));
        }
        return ResponseEntity.ok().build();
    }
}
