package com.baz.hub.pagos.generate_token.grpc;

import com.baz.hub.pagos.generate_token.GenerateTokenRequest;
import com.baz.hub.pagos.generate_token.GenerateTokenResponse;
import com.baz.hub.pagos.generate_token.GenerateTokenServiceGrpc;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;   

@GrpcService
public class GenerateTokenGrpcService  extends GenerateTokenServiceGrpc.GenerateTokenServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(GenerateTokenGrpcService.class);

    @Override
    public void generateToken(GenerateTokenRequest request, StreamObserver<GenerateTokenResponse> responseObserver) {
        log.info("MS2 - GenerateToken llamado. refBusiness={}", request.getRefBusiness());


        String token = UUID.randomUUID().toString().replace("-", "");

        GenerateTokenResponse response = GenerateTokenResponse.newBuilder()
                .setIdPasswordSecurity("SEC-" + System.currentTimeMillis())
                .setToken(token)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
        log.info("MS2 - Token generado correctamente");
    }
}
