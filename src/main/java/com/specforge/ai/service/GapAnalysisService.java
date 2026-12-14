package com.specforge.ai.service;

import com.specforge.ai.agents.gap.GapAnalysisAgent;
import com.specforge.ai.agents.gap.dto.GapAnalysisInput;
import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import org.springframework.stereotype.Service;

@Service
public class GapAnalysisService {
    private final GapAnalysisAgent gapAnalysisAgent;

    public GapAnalysisService(GapAnalysisAgent gapAnalysisAgent) {
        this.gapAnalysisAgent = gapAnalysisAgent;
    }

    public GapAnalysisResult analyzeGaps(GapAnalysisInput input) {
        return gapAnalysisAgent.execute(input);
    }
}
