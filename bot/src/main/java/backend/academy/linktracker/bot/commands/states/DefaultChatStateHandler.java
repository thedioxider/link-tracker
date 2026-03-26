package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.commands.CancelChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import backend.academy.linktracker.bot.commands.StartChatCommand;
import backend.academy.linktracker.bot.commands.StatelessChatCommand;
import backend.academy.linktracker.bot.commands.SubmitChatCommand;
import backend.academy.linktracker.bot.commands.TrackChatCommand;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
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
        long chatId = message.chat().id();
        Optional<ChatCommand> command = context.commandRegistry().parseString(message.text());
        if (command.isEmpty()) return;
        log.atInfo()
                .addKeyValue(
                        "command",
                        ChatCommandRegistry.PREFIX + command.orElseThrow().name())
                .addKeyValue("message", message.text())
                .addKeyValue("command_class", command.orElseThrow()::getClass)
                .log("Command invocation");
        switch (command.orElseThrow()) {
            case StartChatCommand startChatCommand -> {
                try {
                    context.scrapperClient().registerChat(chatId);
                } catch (ScrapperUpdateError e) {
                    log.atDebug().addKeyValue("chatId", chatId).log("Chat already registered");
                }
                startChatCommand.handle(message);
            }
            case StatelessChatCommand stateless -> stateless.handle(message);
            case TrackChatCommand _ -> {
                context.stateRepository().setChatState(chatId, new TrackStateHandler(context, message));
            }
            case CancelChatCommand _, SubmitChatCommand _ -> {}
        }
    }
}
