package com.specforge.ai.orchestration.dto;

import java.util.List;

public record ClarificationRequest(
        List<ClarificationAnswer> answers
) {}