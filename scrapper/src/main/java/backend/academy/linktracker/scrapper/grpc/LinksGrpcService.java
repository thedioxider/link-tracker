package backend.academy.linktracker.scrapper.grpc;

import backend.academy.linktracker.scrapper.data.LinkService;
import backend.academy.linktracker.scrapper.data.model.SubscriptionDTO;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exception.LinkNotTrackedException;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class LinksGrpcService extends LinksServiceGrpc.LinksServiceImplBase {
    private final LinkService linkService;

    @Override
    public void trackLink(Scrapper.TrackLinkRequest request, StreamObserver<Scrapper.LinkResponse> responseObserver) {
        if (request.getUrl().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("url must not be blank")
                    .asRuntimeException());
            return;
        }
        try {
            SubscriptionDTO subscription = linkService.track(
                    request.getChatId(), request.getUrl(), request.getTagsList(), request.getFiltersList());
            responseObserver.onNext(toProto(subscription));
            responseObserver.onCompleted();
        } catch (ChatNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (LinkAlreadyTrackedException e) {
            responseObserver.onError(
                    Status.ALREADY_EXISTS.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void untrackLink(
            Scrapper.UntrackLinkRequest request, StreamObserver<Scrapper.LinkResponse> responseObserver) {
        if (request.getUrl().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("url must not be blank")
                    .asRuntimeException());
            return;
        }
        try {
            SubscriptionDTO subscription = linkService.untrack(request.getChatId(), request.getUrl());
            responseObserver.onNext(toProto(subscription));
            responseObserver.onCompleted();
        } catch (ChatNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (LinkNotTrackedException e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void findTrackedLinks(
            Scrapper.ChatIdRequest request, StreamObserver<Scrapper.ListLinksResponse> responseObserver) {
        try {
            List<SubscriptionDTO> subscriptions = linkService.findAllTracked(request.getChatId());
            Scrapper.ListLinksResponse response = Scrapper.ListLinksResponse.newBuilder()
                    .addAllLinks(subscriptions.stream().map(this::toProto).toList())
                    .setSize(subscriptions.size())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (ChatNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    private Scrapper.LinkResponse toProto(SubscriptionDTO subscription) {
        return Scrapper.LinkResponse.newBuilder()
                .setId(0)
                .setUrl(subscription.link().url())
                .addAllTags(subscription.tags())
                .addAllFilters(subscription.filters())
                .build();
    }
}
