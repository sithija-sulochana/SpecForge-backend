package com.specforge.ai.controller;
import com.specforge.ai.agents.extraction.dto.ExtractionInput;
import com.specforge.ai.agents.extraction.dto.ExtractionResult;
import com.specforge.ai.service.ExtractionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lab/requirements")
public class ExtractionController {

    private final ExtractionService extractionService;

    public ExtractionController(ExtractionService extractionService) {
        this.extractionService = extractionService;
    }

    @PostMapping("/extract")
    public ExtractionResult extractRequirements(
            @Valid @RequestBody ExtractionInput input
    ) {
        System.out.println("Received extraction request: " + input);
        ExtractionResult result = extractionService.extractRequirements(input);
        System.out.println("Extraction result: " + result);
        return extractionService.extractRequirements(input);
    }
}

