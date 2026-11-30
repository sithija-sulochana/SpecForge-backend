package com.specforge.ai.service;

import com.specforge.ai.agents.analyst.AnalystAgent;
import com.specforge.ai.agents.analyst.AnalystMapper;
import com.specforge.ai.agents.analyst.dto.RawAnalystResult;
import com.specforge.ai.agents.analyst.dto.RequirementAnalysis;
import com.specforge.ai.agents.analyst.dto.RequirementAnalysisResult;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import org.springframework.stereotype.Service;

@Service
public class AnalystService {
    private final AnalystAgent analystAgent;
    private final AnalystMapper analystMapper;

    public AnalystService(AnalystAgent analystAgent, AnalystMapper analystMapper) {
        this.analystAgent = analystAgent;
        this.analystMapper = analystMapper;
    }
    public RequirementAnalysis analyzeRequirements(ExtractionResult extractionResult){
        RawAnalystResult rawAnalystResult = analystAgent.analyze(extractionResult);
        return analystMapper.map(extractionResult,rawAnalystResult);
    }
}
