package com.specforge.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

public class GlobalExceptionHandler {
    @ExceptionHandler(WorkflowConflictException.class)
    public ResponseEntity<Map<String,String>>handleWorkflowConflict(WorkflowConflictException e ){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("Message",e.getMessage()));
    }
}
