package com.specforge.ai.controller;

import com.specforge.ai.agents.critic.dto.SrsCriticInput;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import com.specforge.ai.service.SrsCriticalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requirements")
public class SrsCriticController {

    private final SrsCriticalService srsCriticalService;

    public SrsCriticController(SrsCriticalService srsCriticalService) {
        this.srsCriticalService = srsCriticalService;
    }
    @PostMapping("/critic")
    public ResponseEntity<SrsCriticResult> evaluateSrs(@RequestBody SrsCriticInput input){
        return ResponseEntity.ok(srsCriticalService.evaluateSrs(input));
    }
}
