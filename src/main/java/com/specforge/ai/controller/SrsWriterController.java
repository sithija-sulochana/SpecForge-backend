package com.specforge.ai.controller;

import com.specforge.ai.agents.writer.dto.SrsWriterInput;
import com.specforge.ai.agents.writer.dto.SrsWriterResult;
import com.specforge.ai.service.SrsWriterService;
import com.specforge.srs.SrsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requirements")
public class SrsWriterController {
    private final SrsWriterService srsWriterService;

    public SrsWriterController(SrsWriterService srsWriterService) {
        this.srsWriterService = srsWriterService;
    }


    @PostMapping("/srs")
    public SrsWriterResult generateDoc(@Valid @RequestBody SrsWriterInput input) {
        return srsWriterService.writeDocument(input);
    }
}
