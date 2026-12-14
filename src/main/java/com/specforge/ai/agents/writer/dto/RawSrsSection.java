package com.specforge.ai.agents.writer.dto;

import java.util.List;

public record RawSrsSection(
        String content,
        List<String> requirementIds

) {}