package com.specforge.ai.service;

import com.specforge.ai.agents.writer.SrsWriterAgent;
import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import org.springframework.stereotype.Service;

@Service
public class SrsWriterService {
    private final SrsWriterAgent srsWriterAgent;

    public SrsWriterService(SrsWriterAgent srsWriterAgent) {
        this.srsWriterAgent = srsWriterAgent;
    }

    public SrsWriterResult writeDocument(SrsWriterInput input){
        return srsWriterAgent.execute(input);
    }
}
