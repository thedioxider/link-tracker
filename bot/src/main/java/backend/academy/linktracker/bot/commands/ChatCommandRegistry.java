package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.pengrad.telegrambot.TelegramBot;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
public class ChatCommandRegistry {
    @Getter
    private final Map<String, ChatCommand> commands;

    private final TelegramProperties telegramProperties;
    private final UndefinedChatCommandFactory undefinedChatCommandFactory;

    private final Set<String> prefixes = new HashSet<>();
    private List<Pattern> commandPatterns;

    ChatCommandRegistry(
            List<ChatCommand> chatCommands,
            TelegramProperties telegramProperties,
            UndefinedChatCommandFactory undefinedChatCommandFactory) {
        this.telegramProperties = telegramProperties;
        this.undefinedChatCommandFactory = undefinedChatCommandFactory;
        this.commands = chatCommands.stream()
                .peek(command -> {
                    if (command.name() == null || command.name().isBlank())
                        throw new IllegalStateException("Empty delegate is illegal");
                })
                .peek(command -> prefixes.add(command.prefix()))
                .collect(Collectors.toMap(ChatCommand::name, Function.identity(), (a, b) -> {
                    throw new IllegalStateException("Duplicate delegate: " + a.name());
                }));
        this.updateCommandPatterns();
    }

    public void updateCommandPatterns() {
        this.commandPatterns = prefixes.stream()
                .peek(prefix -> {
                    if (prefix == null || prefix.isBlank())
                        throw new IllegalStateException("Empty prefixes are not supported");
                })
                // Matches: {prefix}{name}[@{bot}][ {body}]
                // e.g., "/start", "/help@MyBot", "/track@MyBot https://github.com/..."
                .map(prefix -> Pattern.compile("^" + prefix + "(?<name>[\\w-_]+)(?:@(?<bot>"
                        + (telegramProperties.getBotUsername() != null
                                        && telegramProperties.getBotUsername().isEmpty()
                                ? telegramProperties.getBotUsername()
                                : "[\\w-_]+")
                        + "))?(?:\\s(?<body>.*))?$"))
                .toList();
    }

    // TODO: cover this with tests
    public Optional<ChatCommandInvocation> parseString(String s) {
        for (Pattern pattern : commandPatterns) {
            Matcher matcher = pattern.matcher(s);
            if (!matcher.find()) continue;
            String name = matcher.group("name");
            String body = matcher.group("body");
            ChatCommand command = commands.getOrDefault(name, undefinedChatCommandFactory.produce(name));
            return Optional.of(new ChatCommandInvocation(command, body));
        }
        return Optional.empty();
    }
}
