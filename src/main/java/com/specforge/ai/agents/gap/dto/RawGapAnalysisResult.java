package com.specforge.ai.agents.gap.dto;

import java.util.List;

public record RawGapAnalysisResult(
        String projectName,
        List<RawRequirementGap> gaps
) {}
