package com.specforge.exception;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;


public class WorkflowConflictException extends RuntimeException{

    public WorkflowConflictException(String message) {

        super(message);
    }
}
