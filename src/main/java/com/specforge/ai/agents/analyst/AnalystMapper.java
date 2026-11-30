package com.specforge.ai.agents.analyst;

import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.analyst.dto.RawAnalyzedRequirement;
import com.specforge.ai.agents.analyst.dto.RequirementAnalysis;
import com.specforge.ai.agents.analyst.dto.RequirementAnalysisResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AnalystMapper {
    public RequirementAnalysis map(ExtractionResult extraction, RawAnalystResult rawResult){
        List<RequirementAnalysisResult> analyses = rawResult.analyses().stream()
                .map(this::mapRequirement).toList();
        return new RequirementAnalysis(
                extraction.projectName(),
                extraction.actors(),
                analyses,
                rawResult.overallObservations()
        );
    }

    private RequirementAnalysisResult mapRequirement(RawAnalyzedRequirement raw){
        return new RequirementAnalysisResult(
                raw.requirementId(),
                raw.requirementType(),
                raw.businessRules(),
                raw.userRoles(),
                raw.dependencies(),
                raw.constraints(),
                raw.acceptanceCriteria(),
                raw.qualityScore(),
                raw.issues(),
                raw.suggestions()
        );
    }
}
