package com.baz.hub.pagos.security_orchestrator.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baz.hub.pagos.security_orchestrator.dto.OrchestratorRequest;
import com.baz.hub.pagos.security_orchestrator.dto.OrchestratorResponse;
import com.baz.hub.pagos.security_orchestrator.service.SecurityOrchestratorService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/v1/security/tokens")
public class SecurityController {

    private final SecurityOrchestratorService service;

    public SecurityController(SecurityOrchestratorService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    public ResponseEntity<OrchestratorResponse> generate(
            @Valid @RequestBody OrchestratorRequest request) {

        return ResponseEntity.ok(service.executeFlow(request));
    }
    
}
