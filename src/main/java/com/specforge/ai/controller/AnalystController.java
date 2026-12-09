package com.specforge.ai.controller;

import com.specforge.ai.agents.analyst.dto.AnalystInput;
import com.specforge.ai.agents.analyst.dto.RequirementAnalysis;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.service.AnalystService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lab/analyst")
public class AnalystController {
    private final AnalystService analystService;

    public AnalystController(AnalystService analystService) {
        this.analystService = analystService;
    }

    @PostMapping("/analyze")
    public RequirementAnalysis analysis(@RequestBody AnalystInput input){
        return analystService.analyzeRequirements(input     );
    }
}
