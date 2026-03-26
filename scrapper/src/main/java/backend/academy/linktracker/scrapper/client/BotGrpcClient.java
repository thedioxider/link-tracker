package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.bot.grpc.Bot;
import backend.academy.linktracker.bot.grpc.UpdatesServiceGrpc;
import backend.academy.linktracker.scrapper.client.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.exception.BotUpdateError;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class BotGrpcClient implements BotClient {
    private final UpdatesServiceGrpc.UpdatesServiceBlockingStub stub;

    @Override
    public void sendLinkUpdate(LinkUpdate linkUpdate) {
        Bot.LinkUpdateRequest request = Bot.LinkUpdateRequest.newBuilder()
                .setId(linkUpdate.id())
                .setUrl(linkUpdate.url().toString())
                .setDescription(linkUpdate.description())
                .addAllTgChatIds(linkUpdate.tgChatIds())
                .build();
        try {
            stub.handleUpdate(request);
        } catch (StatusRuntimeException e) {
            log.atError()
                    .addKeyValue("status", e.getStatus().getCode())
                    .addKeyValue("description", e.getStatus().getDescription())
                    .log("gRPC bot update failed");
            throw new BotUpdateError();
        }
    }
}
