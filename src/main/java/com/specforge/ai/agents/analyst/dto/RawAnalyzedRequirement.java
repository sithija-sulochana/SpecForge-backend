package com.specforge.ai.agents.analyst.dto;

import com.specforge.ai.enums.RequirementType;

import java.util.List;

public record RawAnalyzedRequirement(
        String requirementId,
        RequirementType requirementType,
        List<String> businessRules,
        List<String> userRoles,
        List<String> dependencies,
        List<String> constraints,
        List<String> acceptanceCriteria,
        Double qualityScore,
        List<String> issues,
        List<String> suggestions
) {}