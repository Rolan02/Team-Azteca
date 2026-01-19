package com.baz.hub.pagos.security_orchestrator.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrchestratorRequest {
    @NotBlank
    private String refBusiness;
    @NotBlank
    private String fingerprint;
    
}
