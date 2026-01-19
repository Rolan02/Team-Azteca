package com.baz.hub.pagos.security_orchestrator.dto;

import java.time.Instant;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StepResponse {
    private String name;
    private boolean success;
    private String result;
    private String error;
    private long durationMs;
    private Instant timestamp;
    
}
