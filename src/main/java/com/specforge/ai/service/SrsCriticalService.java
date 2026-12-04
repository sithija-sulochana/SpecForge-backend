package com.specforge.ai.service;

import com.specforge.ai.agents.critic.SrsCriticAgent;
import com.specforge.ai.agents.critic.dto.SrsCriticInput;
import com.specforge.ai.agents.critic.dto.SrsCriticResult;
import org.springframework.stereotype.Service;

@Service
public class SrsCriticalService {
    private final SrsCriticAgent srsCriticAgent;

    public SrsCriticalService(SrsCriticAgent srsCriticAgent) {
        this.srsCriticAgent = srsCriticAgent;
    }

    public SrsCriticResult evaluateSrs(SrsCriticInput input){
        return srsCriticAgent.execute(input);
    }
}
