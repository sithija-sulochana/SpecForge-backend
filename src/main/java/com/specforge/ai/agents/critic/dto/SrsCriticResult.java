package com.specforge.ai.agents.critic.dto;

import java.util.List;

public record SrsCriticResult(

        String projectName,
        double groundednessScore,
        double coverageScore,
        double consistencyScore,
        double clarityScore,
        double overallScore,
        List<CriticalIssue> issues,
        boolean requiresRevision

) {}
