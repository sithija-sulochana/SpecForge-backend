package com.specforge.ai.agents.writer.dto;

import com.specforge.ai.enums.SrsSectionType;

import java.util.List;

public record SrsSection(

        int sectionNumber,

        SrsSectionType type,

        String title,

        String content,

        List<String> requirementIds

) {}