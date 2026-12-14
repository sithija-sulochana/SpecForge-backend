package com.specforge.ai.agents.analyst.dto;

import java.util.List;

public record RequirementAnalysis(
        String projectName,
        List<?> actors,
        List<RequirementAnalysisResult> analyses,
        List<String> overallObservations
) {
}
