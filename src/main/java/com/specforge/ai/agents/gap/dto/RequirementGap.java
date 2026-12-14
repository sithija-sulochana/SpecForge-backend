package com.specforge.ai.agents.gap.dto;

import com.specforge.ai.enums.GapSeverity;
import com.specforge.ai.enums.GapType;

import java.util.List;

public record RequirementGap(
        String gapId,
        List<String> requirementIds,
        GapType type,
        GapSeverity severity,
        String description,
        String reason,
        String clarificationQuestion,
        boolean blocking,
        double confidence
) {}
