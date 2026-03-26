package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public final class ChatCommandRegistry {
    public static final String PREFIX = "/";

    private final Map<String, ChatCommand> commands;

    private final TelegramProperties telegramProperties;
    private final UndefinedChatCommandFactory undefinedChatCommandFactory;

    private Pattern commandPattern;
    private String compiledBotUsername;

    public ChatCommandRegistry(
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
                .collect(Collectors.toMap(command -> command.name().toLowerCase(), Function.identity(), (a, b) -> {
                    throw new IllegalStateException("Duplicate delegate: " + a.name());
                }));
        this.updateCommandPattern();
    }

    private void updateCommandPattern() {
        String botPattern;
        if (telegramProperties.getBotUsername() != null
                && !telegramProperties.getBotUsername().isBlank()
                && !telegramProperties.getBotUsername().equalsIgnoreCase(compiledBotUsername)) {
            compiledBotUsername = telegramProperties.getBotUsername();
            botPattern = Pattern.quote(compiledBotUsername);
        } else if (commandPattern == null) {
            botPattern = "[\\w-_]+";
        } else {
            return;
        }
        commandPattern = Pattern.compile(
                "^" + PREFIX + "(?<name>[\\w-_]+)(?i:@(?<bot>" + botPattern + "))?(?:\\s(?<body>.*))?$");
    }

    private Pattern getCommandPattern() {
        updateCommandPattern();
        return commandPattern;
    }

    public Optional<ChatCommand> parseString(String s) {
        if (s == null) return Optional.empty();
        Matcher matcher = getCommandPattern().matcher(s);
        if (matcher.find()) {
            String name = matcher.group("name");
            String body = matcher.group("body");
            ChatCommand command = commands.getOrDefault(name.toLowerCase(), undefinedChatCommandFactory.produce(name));
            return Optional.of(command);
        }
        return Optional.empty();
    }

    // TODO: sort commands for better navigation
    public List<ChatCommand> getDocumentedCommands() {
        return commands.values().stream().filter(ChatCommand::documented).toList();
    }
}
