package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.client.dto.LinkResponse;
import backend.academy.linktracker.bot.client.dto.ListLinksResponse;
import backend.academy.linktracker.bot.client.dto.RemoveLinkRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface ScrapperClient {
    String TG_CHAT_ID = "Tg-Chat-Id";

    @PostExchange("/tg-chat/{id}")
    void registerChat(@PathVariable long id);

    @DeleteExchange("/tg-chat/{id}")
    void unregisterChat(@PathVariable long id);

    @GetExchange("/links")
    ListLinksResponse findTrackedLinks(@RequestHeader(TG_CHAT_ID) long chatId);

    @PostExchange("/links")
    LinkResponse trackLink(@RequestHeader(TG_CHAT_ID) long chatId, @RequestBody AddLinkRequest request);

    // TODO: /exit command
    @DeleteExchange("/links")
    LinkResponse untrackLink(@RequestHeader(TG_CHAT_ID) long chatId, @RequestBody RemoveLinkRequest request);
}
