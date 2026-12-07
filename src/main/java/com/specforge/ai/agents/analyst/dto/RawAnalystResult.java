package com.specforge.ai.agents.analyst.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.List;

public record RawAnalystResult (
        List<RawAnalyzedRequirement> analyses,
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> overallObservations
){
}
