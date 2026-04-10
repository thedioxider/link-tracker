package backend.academy.linktracker.scrapper.grpc;

import backend.academy.linktracker.scrapper.data.LinkRepository;
import backend.academy.linktracker.scrapper.data.model.Link;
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
    private final LinkRepository linkRepository;

    @Override
    public void trackLink(Scrapper.TrackLinkRequest request, StreamObserver<Scrapper.LinkResponse> responseObserver) {
        if (request.getUrl().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("url must not be blank")
                    .asRuntimeException());
            return;
        }
        try {
            Link link = linkRepository.track(
                    request.getChatId(), request.getUrl(), request.getTagsList(), request.getFiltersList());
            responseObserver.onNext(toProto(link));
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
            Link link = linkRepository.untrack(request.getChatId(), request.getUrl());
            responseObserver.onNext(toProto(link));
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
            List<Link> links = linkRepository.findAllTracked(request.getChatId());
            Scrapper.ListLinksResponse response = Scrapper.ListLinksResponse.newBuilder()
                    .addAllLinks(links.stream().map(this::toProto).toList())
                    .setSize(links.size())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (ChatNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    private Scrapper.LinkResponse toProto(Link link) {
        return Scrapper.LinkResponse.newBuilder()
                .setId(link.id())
                .setUrl(link.url())
                .addAllTags(link.tags())
                .addAllFilters(link.filters())
                .build();
    }
}
