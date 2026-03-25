package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Message;
import org.jspecify.annotations.NonNull;

public non-sealed interface StatelessChatCommand extends ChatCommand {
    void handle(@NonNull Message message);
}
