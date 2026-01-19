package com.baz.hub.pagos.register_token.grpc;

import net.devh.boot.grpc.server.service.GrpcService;
import com.baz.hub.pagos.register_token.RegisterTokenServiceGrpc;

import io.grpc.stub.StreamObserver;

import com.baz.hub.pagos.register_token.RegisterTokenRequest;
import com.baz.hub.pagos.register_token.RegisterTokenResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@GrpcService
public class RegisterTokenGrpcService extends RegisterTokenServiceGrpc.RegisterTokenServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(RegisterTokenGrpcService.class);

    @Override
    public void registerToken(
            RegisterTokenRequest request,
            StreamObserver<RegisterTokenResponse> responseObserver) {

        log.info("MS3 - PersisteToken llamado. refBusiness={}");

        boolean saved = request.getToken() != null
                && !request.getToken().isBlank();

        RegisterTokenResponse response = RegisterTokenResponse.newBuilder()
                .setSaved(saved)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
        log.info("MS3 - Token Registrado correctamente");
    }
}