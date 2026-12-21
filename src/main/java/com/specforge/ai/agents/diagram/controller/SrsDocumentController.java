package com.specforge.ai.agents.diagram.controller;

import com.specforge.ai.agents.diagram.dto.ExportedDocument;
import com.specforge.ai.agents.diagram.dto.SrsDocument;
import com.specforge.ai.agents.diagram.service.SrsDocumentService;
import com.specforge.ai.enums.DocumentFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflow")
public class SrsDocumentController {
    private final SrsDocumentService srsDocumentService;

    public SrsDocumentController(SrsDocumentService srsDocumentService) {
        this.srsDocumentService = srsDocumentService;
    }

    @GetMapping("/{workflowId}/document")
    public SrsDocument getDocument(@PathVariable String workflowId) {
        return srsDocumentService.getSrsDocument(workflowId);
    }

    @GetMapping("/{workflowId}/export")
    public ResponseEntity<byte[]> exportDocument(@PathVariable String workflowId, @RequestParam(name= "format",defaultValue = "MARKDOWN") DocumentFormat format) {

        ExportedDocument document = srsDocumentService.exportedDocument(workflowId, format);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(document.fileName()).build());

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(
                        MediaType.parseMediaType(
                                document.contentType()
                        )
                )
                .contentLength(document.content().length)
                .body(document.content());
    }
}
