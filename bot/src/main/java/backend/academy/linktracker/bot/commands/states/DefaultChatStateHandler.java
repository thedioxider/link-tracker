package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.commands.CancelChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import backend.academy.linktracker.bot.commands.StatelessChatCommand;
import backend.academy.linktracker.bot.commands.SubmitChatCommand;
import backend.academy.linktracker.bot.commands.TrackChatCommand;
import com.pengrad.telegrambot.model.Message;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public final class DefaultChatStateHandler implements ChatStateHandler {
    private final ChatContext context;

    @Override
    public void handleMessage(Message message) {
        // TODO: register new chats
        Optional<ChatCommand> command = context.commandRegistry().parseString(message.text());
        if (command.isEmpty()) return;
        log.atInfo()
                .addKeyValue(
                        "command", ChatCommandRegistry.PREFIX + command.get().name())
                .addKeyValue("message", message.text())
                .addKeyValue("command_class", command.get()::getClass)
                .log("Command invocation");
        switch (command.get()) {
            case StatelessChatCommand stateless -> stateless.handle(message);
            case TrackChatCommand track -> {
                context.stateRepository().setChatState(message.chat().id(), new TrackStateHandler(context, message));
            }
            case CancelChatCommand _, SubmitChatCommand _ -> {}
        }
    }
}
