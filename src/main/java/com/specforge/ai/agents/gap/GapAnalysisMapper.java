package com.specforge.ai.agents.gap;

import com.specforge.ai.agents.gap.dto.GapAnalysisResult;
import com.specforge.ai.agents.gap.dto.RawGapAnalysisResult;
import com.specforge.ai.agents.gap.dto.RawRequirementGap;
import com.specforge.ai.agents.gap.dto.RequirementGap;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GapAnalysisMapper{
    public GapAnalysisResult toFinalResult(RawGapAnalysisResult rawResult) {
        if(rawResult == null || rawResult.gaps() == null){
            throw new IllegalArgumentException("RawGapAnalysisResult or its gaps cannot be null");
        }
        List<RequirementGap> gaps = new ArrayList<>();
        int counter = 1;
        for(RawRequirementGap rawGap : rawResult.gaps()){
            if(rawGap == null){
                throw new IllegalArgumentException("RawRequirementGap cannot be null");
            }
            String gapId = String.format("GAP-%03d", counter++);

            RequirementGap gap = new RequirementGap(
                    gapId,
                    rawGap.requirementIds(),
                    rawGap.type(),
                    rawGap.severity(),
                    rawGap.description(),
                    rawGap.reason(),
                    rawGap.clarificationQuestion(),
                    rawGap.blocking(),
                    rawGap.confidence()
            );

            gaps.add(gap);
        }
        boolean requiresClassification = gaps.stream().anyMatch(RequirementGap::blocking);
        return new GapAnalysisResult(rawResult.projectName(), gaps,requiresClassification);
    }

    }
