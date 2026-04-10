package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.client.dto.LinkResponse;
import backend.academy.linktracker.bot.client.dto.ListLinksResponse;
import backend.academy.linktracker.bot.client.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.ScrapperUpdateError;
import backend.academy.linktracker.scrapper.grpc.LinksServiceGrpc;
import backend.academy.linktracker.scrapper.grpc.Scrapper;
import backend.academy.linktracker.scrapper.grpc.TgChatServiceGrpc;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ScrapperGrpcClient implements ScrapperClient {
    private final TgChatServiceGrpc.TgChatServiceBlockingStub chatStub;
    private final LinksServiceGrpc.LinksServiceBlockingStub linksStub;

    @Override
    public void registerChat(long id) {
        try {
            chatStub.registerChat(
                    Scrapper.ChatIdRequest.newBuilder().setChatId(id).build());
        } catch (StatusRuntimeException e) {
            throw mapException(e);
        }
    }

    @Override
    public void unregisterChat(long id) {
        try {
            chatStub.unregisterChat(
                    Scrapper.ChatIdRequest.newBuilder().setChatId(id).build());
        } catch (StatusRuntimeException e) {
            throw mapException(e);
        }
    }

    @Override
    public ListLinksResponse findTrackedLinks(long chatId) {
        try {
            Scrapper.ListLinksResponse response = linksStub.findTrackedLinks(
                    Scrapper.ChatIdRequest.newBuilder().setChatId(chatId).build());
            return new ListLinksResponse(
                    response.getLinksList().stream().map(this::fromProto).toList(), response.getSize());
        } catch (StatusRuntimeException e) {
            throw mapException(e);
        }
    }

    @Override
    public LinkResponse trackLink(long chatId, AddLinkRequest request) {
        try {
            Scrapper.LinkResponse response = linksStub.trackLink(Scrapper.TrackLinkRequest.newBuilder()
                    .setChatId(chatId)
                    .setUrl(request.url().toString())
                    .addAllTags(request.tags())
                    .addAllFilters(request.filters())
                    .build());
            return fromProto(response);
        } catch (StatusRuntimeException e) {
            throw mapException(e);
        }
    }

    @Override
    public LinkResponse untrackLink(long chatId, RemoveLinkRequest request) {
        try {
            Scrapper.LinkResponse response = linksStub.untrackLink(Scrapper.UntrackLinkRequest.newBuilder()
                    .setChatId(chatId)
                    .setUrl(request.url())
                    .build());
            return fromProto(response);
        } catch (StatusRuntimeException e) {
            throw mapException(e);
        }
    }

    private LinkResponse fromProto(Scrapper.LinkResponse proto) {
        return new LinkResponse(proto.getId(), proto.getUrl(), proto.getTagsList(), proto.getFiltersList());
    }

    private ScrapperUpdateError mapException(StatusRuntimeException e) {
        String code =
                switch (e.getStatus().getCode()) {
                    case NOT_FOUND -> "404";
                    case ALREADY_EXISTS -> "409";
                    default -> "500";
                };
        return new ScrapperUpdateError(new backend.academy.linktracker.bot.api.dto.ApiErrorResponse(
                code, e.getStatus().getDescription(), e.getClass().getName(), e.getMessage(), java.util.List.of()));
    }
}
