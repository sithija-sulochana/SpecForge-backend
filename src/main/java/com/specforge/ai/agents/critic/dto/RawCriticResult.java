package com.specforge.ai.agents.critic.dto;

import java.util.List;

public record RawCriticResult(

        double groundednessScore,
        double coverageScore,
        double consistencyScore,
        double clarityScore,
        List<RawCriticIssue> issues

) {}
