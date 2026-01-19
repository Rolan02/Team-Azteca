package com.baz.hub.pagos.security_orchestrator.dto;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class OrchestratorResponse {

    private boolean success;
    private String token;
    private String securityKeyId;
    private long expiresAt;
    private List<StepResponse> steps;
    private long totalDurationMs;
    
}
