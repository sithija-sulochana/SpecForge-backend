package com.specforge.ai.controller;

import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.service.GapAnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requirements")
public class GapAnalysisController {
    private final GapAnalysisService gapAnalysisService;

    public GapAnalysisController(GapAnalysisService gapAnalysisService) {
        this.gapAnalysisService = gapAnalysisService;
    }

    @PostMapping("/gap")
    public GapAnalysisResult extractGap(@Valid @RequestBody GapAnalysisInput input) {
        System.out.println("Received gap analysis request: " + input);
        GapAnalysisResult result = gapAnalysisService.analyzeGaps(input);
        System.out.println("Gap analysis result: " + result);
        return result;
    }


}
