package backend.academy.linktracker.bot.commands.states;

import backend.academy.linktracker.bot.commands.CancelChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommand;
import backend.academy.linktracker.bot.commands.ChatCommandRegistry;
import backend.academy.linktracker.bot.commands.StartChatCommand;
import backend.academy.linktracker.bot.commands.StatelessChatCommand;
import backend.academy.linktracker.bot.commands.SubmitChatCommand;
import backend.academy.linktracker.bot.commands.TrackChatCommand;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JsonTypeName("DEFAULT")
public record DefaultState() implements ChatState {
    public ChatState handleMessage(ChatContext context, Message message, boolean subsequent) {
        long chatId = message.chat().id();
        Optional<ChatCommand> command = context.commandRegistry().parseString(message.text());
        if (command.isEmpty()) return this;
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
                return TrackLinkState.from(context, message);
            }
            case CancelChatCommand _, SubmitChatCommand _ -> {
                if (!subsequent) {
                    context.loggedBot().sendMessage(new SendMessage(chatId, """
                        Но ничего не произошло...

                        <b>/cancel</b> ~ Список доступных команд
                        """).parseMode(ParseMode.HTML));
                }
            }
        }
        return this;
    }

    @Override
    public ChatState handleMessage(ChatContext context, Message message) {
        return handleMessage(context, message, false);
    }
}
