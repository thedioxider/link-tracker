package backend.academy.linktracker.bot.commands.states;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.pengrad.telegrambot.model.Message;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
public sealed interface ChatState permits DefaultState, TrackLinkState {
    ChatState handleMessage(ChatContext context, Message message);
}
