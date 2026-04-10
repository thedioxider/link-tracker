package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramLoggedBot;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.client.dto.LinkResponse;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import backend.academy.linktracker.bot.util.Parsing;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ListChatCommand implements StatelessChatCommand {
    private final TelegramLoggedBot loggedBot;
    private final ScrapperClient scrapperClient;

    @Override
    public void handle(@NonNull Message message) {
        long chatId = message.chat().id();
        String[] args = message.text().split("\\s+");
        List<String> tags = new ArrayList<>();
        if (args.length > 1) {
            if (Arrays.stream(args)
                    .skip(1)
                    .allMatch(arg -> Parsing.TAG_PATTERN.matcher(arg).find())) {
                tags.addAll(Arrays.stream(args).skip(1).toList());
            } else {
                loggedBot.sendMessage(new SendMessage(chatId, "Неверный формат тегов"));
                return;
            }
        }
        List<LinkResponse> links;
        try {
            links = scrapperClient.findTrackedLinks(chatId).links();
        } catch (ScrapperUpdateError e) {
            if (e.getCode() == 404) {
                loggedBot.sendMessage(new SendMessage(chatId, "Перед использованием бота зарегистрируйтесь: /start"));
            }
            return;
        }
        links = links.stream()
                .filter(link -> new HashSet<>(link.tags()).containsAll(tags))
                .toList();
        StringBuilder sb = new StringBuilder();
        sb.append("\uD83D\uDD17 ");
        if (links.isEmpty()) {
            sb.append("Отслеживаемые ссылки%s отсутствуют"
                    .formatted(tags.isEmpty() ? "" : ", удовлетворяющие критериям,"));
        } else {
            sb.append("Отслеживаемые ссылки:");
            AtomicInteger i = new AtomicInteger();
            for (var link : links) {
                sb.append("\n\n%d. %s".formatted(i.incrementAndGet(), link.url()));
                if (!link.tags().isEmpty()) {
                    sb.append("\n\uD83D\uDCCC %s"
                            .formatted(link.tags().stream()
                                    .map(tag -> "<i>" + tag + "</i>")
                                    .collect(Collectors.joining(" ~ "))));
                }
            }
        }
        loggedBot.sendMessage(new SendMessage(chatId, sb.toString()).parseMode(ParseMode.HTML));
    }

    @Override
    public String name() {
        return "list";
    }

    @Override
    public String description() {
        return "Вывести список отслеживаемых ссылок";
    }
}
