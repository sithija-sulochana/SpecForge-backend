package com.specforge.ai.agents.gap.dto;

import java.util.List;

public record GapAnalysisResult(
        String projectName,
        List<RequirementGap> gaps,
        boolean requiresClarification
) {}
