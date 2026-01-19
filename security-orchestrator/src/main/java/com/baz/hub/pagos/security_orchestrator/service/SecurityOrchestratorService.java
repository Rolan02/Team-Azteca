package com.baz.hub.pagos.security_orchestrator.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.baz.hub.pagos.generate_token.GenerateTokenRequest;
import com.baz.hub.pagos.generate_token.GenerateTokenResponse;
import com.baz.hub.pagos.generate_token.GenerateTokenServiceGrpc;

import com.baz.hub.pagos.register_token.RegisterTokenRequest;
import com.baz.hub.pagos.register_token.RegisterTokenResponse;
import com.baz.hub.pagos.register_token.RegisterTokenServiceGrpc;

import com.baz.hub.pagos.validate_token.ValidateTokenRequest;
import com.baz.hub.pagos.validate_token.ValidateTokenResponse;
import com.baz.hub.pagos.validate_token.ValidateTokenServiceGrpc;

import com.baz.hub.pagos.security_orchestrator.dto.OrchestratorRequest;
import com.baz.hub.pagos.security_orchestrator.dto.OrchestratorResponse;
import com.baz.hub.pagos.security_orchestrator.dto.StepResponse;

import net.devh.boot.grpc.client.inject.GrpcClient;

@Service
public class SecurityOrchestratorService {

    private static final Logger log = LoggerFactory.getLogger(SecurityOrchestratorService.class);

    @GrpcClient("generate-token")
    private GenerateTokenServiceGrpc.GenerateTokenServiceBlockingStub generateStub;

    @GrpcClient("register-token")
    private RegisterTokenServiceGrpc.RegisterTokenServiceBlockingStub registerStub;

    @GrpcClient("validate-token")
    private ValidateTokenServiceGrpc.ValidateTokenServiceBlockingStub validateStub;

    public OrchestratorResponse executeFlow(OrchestratorRequest request) {

        log.info("MS1 - Iniciando Flujo de Orquestacion llamado. refBusiness={}", request.getRefBusiness());

        long totalStart = System.currentTimeMillis();
        List<StepResponse> steps = new ArrayList<>();

        String token = null;
        String securityKeyId = null;
        long expiresAt = 0;

        // ========== STEP 1 - TOKEN GENERATION ==========
        long startGen = System.currentTimeMillis();
        try {
            GenerateTokenRequest genReq = GenerateTokenRequest.newBuilder()
                    .setRefBusiness(request.getRefBusiness())
                    .setFingerprint(request.getFingerprint())
                    .build();

            GenerateTokenResponse genRes = generateStub.generateToken(genReq);

            token = genRes.getToken();
            securityKeyId = genRes.getIdPasswordSecurity();
            expiresAt = Instant.now().plusSeconds(300).getEpochSecond();

            steps.add(StepResponse.builder()
                    .name("TOKEN_GENERATION")
                    .success(true)
                    .result(token)
                    .durationMs(System.currentTimeMillis() - startGen)
                    .timestamp(Instant.now())
                    .build());

        } catch (Exception e) {
            steps.add(errorStep("TOKEN_GENERATION", e, startGen));
            return buildFinalResponse(false, steps, totalStart);
        }

        // ========== STEP 2 - TOKEN REGISTRATION ==========
        long startReg = System.currentTimeMillis();
        try {
            RegisterTokenRequest regReq = RegisterTokenRequest.newBuilder()
                    .setIdPasswordSecurity(securityKeyId)
                    .setToken(token)
                    .build();

            RegisterTokenResponse regRes = registerStub.registerToken(regReq);

            steps.add(StepResponse.builder()
                    .name("TOKEN_REGISTRATION")
                    .success(regRes.getSaved())
                    .result("REGISTERED")
                    .durationMs(System.currentTimeMillis() - startReg)
                    .timestamp(Instant.now())
                    .build());

        } catch (Exception e) {
            steps.add(errorStep("TOKEN_REGISTRATION", e, startReg));
            return buildFinalResponse(false, steps, totalStart);
        }

        // ========== STEP 3 - TOKEN VALIDATION ==========
        long startVal = System.currentTimeMillis();
        try {
            ValidateTokenRequest valReq = ValidateTokenRequest.newBuilder()
                    .setToken(token)
                    .setJsonBody("{}")
                    .build();

            ValidateTokenResponse valRes = validateStub.validateToken(valReq);

            steps.add(StepResponse.builder()
                    .name("TOKEN_VALIDATION")
                    .success(valRes.getValid())
                    .result(valRes.getValid() ? "VALID" : "INVALID")
                    .durationMs(System.currentTimeMillis() - startVal)
                    .timestamp(Instant.now())
                    .build());

            return OrchestratorResponse.builder()
                    .success(valRes.getValid())
                    .token(token)
                    .securityKeyId(securityKeyId)
                    .expiresAt(expiresAt)
                    .steps(steps)
                    .totalDurationMs(System.currentTimeMillis() - totalStart)
                    .build();

        } catch (Exception e) {
            steps.add(errorStep("TOKEN_VALIDATION", e, startVal));
            return buildFinalResponse(false, steps, totalStart);
        }
    }

    // ===== Helpers =====

    private StepResponse errorStep(String name, Exception e, long startTime) {
        return StepResponse.builder()
                .name(name)
                .success(false)
                .error(e.getMessage())
                .durationMs(System.currentTimeMillis() - startTime)
                .timestamp(Instant.now())
                .build();
    }

    private OrchestratorResponse buildFinalResponse(boolean success, List<StepResponse> steps, long totalStart) {
        return OrchestratorResponse.builder()
                .success(success)
                .steps(steps)
                .totalDurationMs(System.currentTimeMillis() - totalStart)
                .build();
    }
}