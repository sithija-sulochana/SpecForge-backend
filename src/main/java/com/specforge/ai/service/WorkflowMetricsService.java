package com.specforge.ai.service;

import com.specforge.ai.orchestration.dto.StageExecutionMetric;
import com.specforge.ai.orchestration.state.WorkflowState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.function.Supplier;

@Service
@Slf4j
public class WorkflowMetricsService {
    public <T> T measure(WorkflowState state, String stage, Supplier<T> operation){
        Instant startedAt = Instant.now();
        long startTime = System.nanoTime();
        boolean successful = false;
        String errorMessage = null;
        try{

            T result = operation.get();
            successful = true;
            return result;


        }catch (RuntimeException e){
            errorMessage = e.getClass().getSimpleName();
            log.error("Error during operation in stage {}: {}", stage, errorMessage, e);
            throw e;
        }finally {
            Instant endTime = Instant.now();
            long elapsedTimeInSec = (System.nanoTime() -startTime)/1000;
            state.addExecutionMetric(new StageExecutionMetric(stage,startedAt , elapsedTimeInSec,successful, errorMessage));
        }
    }
}
