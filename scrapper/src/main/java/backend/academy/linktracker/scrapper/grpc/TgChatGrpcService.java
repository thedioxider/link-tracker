package backend.academy.linktracker.scrapper.grpc;

import backend.academy.linktracker.scrapper.data.ChatRepository;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class TgChatGrpcService extends TgChatServiceGrpc.TgChatServiceImplBase {
    private final ChatRepository chatRepository;

    @Override
    public void registerChat(Scrapper.ChatIdRequest request, StreamObserver<Empty> responseObserver) {
        try {
            chatRepository.register(request.getChatId());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (ChatAlreadyExistsException e) {
            responseObserver.onError(
                    Status.ALREADY_EXISTS.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void unregisterChat(Scrapper.ChatIdRequest request, StreamObserver<Empty> responseObserver) {
        try {
            chatRepository.delete(request.getChatId());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (ChatNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}
