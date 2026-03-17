package backend.academy.linktracker.bot.commands;

import lombok.Getter;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ChatCommandRegistry {
    @Getter
    private final Map<String, ChatCommand> commands;

    ChatCommandRegistry(List<ChatCommand> chatCommands) {
        this.commands = chatCommands.stream()
                .filter(command -> {
                    if (command.command() == null || command.command().isBlank())
                        throw new IllegalStateException("Empty command is illegal");
                    else return true;
                })
                .collect(Collectors.toMap(ChatCommand::command, Function.identity(), (a, b) -> {
                    throw new IllegalStateException("Duplicate command: " + a.command());
                }));
    }
}
