package com.baz.hub.pagos.validate_token.grpc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.baz.hub.pagos.validate_token.ValidateTokenRequest;
import com.baz.hub.pagos.validate_token.ValidateTokenResponse;
import com.baz.hub.pagos.validate_token.ValidateTokenServiceGrpc;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class ValidateTokenGrpcService extends ValidateTokenServiceGrpc.ValidateTokenServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(ValidateTokenGrpcService.class);
   
    @Override
    public void validateToken(
        ValidateTokenRequest request,
            StreamObserver<ValidateTokenResponse> responseObserver) {

                log.info("MS4 - ValidateToken llamado. refBusiness={}");

        boolean isValid = isTokenValid(request.getToken());

        ValidateTokenResponse response = ValidateTokenResponse.newBuilder()
                .setValid(isValid)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();

        log.info("MS4 - Token Validado correctamente");
    }

    private boolean isTokenValid(String token) {
        return token != null
                && !token.isBlank()
                && token.length() >= 32; 
    }
}
