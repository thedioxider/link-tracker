package backend.academy.linktracker.bot.grpc;

import backend.academy.linktracker.bot.service.LinkUpdateNotifier;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class UpdatesGrpcService extends UpdatesServiceGrpc.UpdatesServiceImplBase {
    private final LinkUpdateNotifier notifier;

    @Override
    public void handleUpdate(Bot.LinkUpdateRequest request, StreamObserver<Empty> responseObserver) {
        if (request.getUrl().isBlank()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription("url must not be blank").asRuntimeException());
            return;
        }
        if (request.getDescription().isBlank()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("description must not be blank")
                            .asRuntimeException());
            return;
        }
        if (request.getTgChatIdsList().isEmpty()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("tgChatIds must not be empty")
                            .asRuntimeException());
            return;
        }

        notifier.notify(request.getUrl(), request.getDescription(), request.getTgChatIdsList());
        responseObserver.onNext(Empty.getDefaultInstance());
        responseObserver.onCompleted();
    }
}
