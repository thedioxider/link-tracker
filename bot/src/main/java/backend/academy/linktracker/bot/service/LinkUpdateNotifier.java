package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkUpdateNotifier {
    private final TelegramLoggedBot loggedBot;

    public void notify(String url, String description, List<Long> chatIds) {
        log.atInfo().addKeyValue("url", url).log("Link update");
        String message = "<b>\uD83D\uDD14 Обновление ~ %s</b>\n\n%s".formatted(HtmlUtils.htmlEscape(url), description);
        for (long chatId : chatIds) {
            loggedBot.sendMessage(new SendMessage(chatId, message).parseMode(ParseMode.HTML));
        }
    }
}
