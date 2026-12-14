package com.specforge.ai.orchestration.dto;

import java.time.Instant;

public record StageExecutionMetric(
        String stage,

        Instant startedAt,

        long durationMs,

        boolean successful,

        String errorMessage
) {
}
