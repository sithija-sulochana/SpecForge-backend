package com.specforge.ai.agents.critic.dto;

import com.specforge.ai.enums.CriticIssueType;
import com.specforge.ai.enums.CriticSeverity;
import com.specforge.ai.enums.SrsSectionType;

import java.util.List;

public record RawCriticIssue(

        SrsSectionType sectionType,
        List<String> requirementIds,
        CriticIssueType type,
        CriticSeverity severity,
        String description,
        String problematicContent,
        String evidence,
        String recommendation,
        double confidence

) {}