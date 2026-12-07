package com.specforge.ai.orchestration.dto;


public record ResolvedClarification(
        int round,
        String gapId,
        String question,
        String answer

) {}