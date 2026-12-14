package com.specforge.ai.agents.analyst.dto;

import java.util.List;

public record RawAnalystResult (
        List<RawAnalyzedRequirement> analyses,
        List<String> overallObservations
){
}
