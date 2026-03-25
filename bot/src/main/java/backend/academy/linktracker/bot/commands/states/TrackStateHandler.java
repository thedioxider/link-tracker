package backend.academy.linktracker.bot.commands.states;

import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class TrackStateHandler implements ChatStateHandler {
    private final ChatContext context;

    @Override
    public void handleMessage(Message message) {
        // TODO
    }
}
