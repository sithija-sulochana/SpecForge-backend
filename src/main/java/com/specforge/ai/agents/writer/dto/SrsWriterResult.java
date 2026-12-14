package com.specforge.ai.agents.writer.dto;

import java.util.List;

public record SrsWriterResult(

        String projectName,

        String version,

        List<SrsSection> sections

) {}
