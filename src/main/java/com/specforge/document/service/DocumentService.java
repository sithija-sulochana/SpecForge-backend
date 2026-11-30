package com.specforge.document.service;

import com.specforge.document.dto.ProcessedDocument;
import com.specforge.document.processor.DocumentProcessor;
import com.specforge.document.processor.TextCleaner;
import com.specforge.document.validation.DocumentValidator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {
    private final DocumentValidator documentValidator;
    private final DocumentProcessor documentProcessor;
    private final TextCleaner textCleaner;

    public DocumentService(DocumentValidator documentValidator, DocumentProcessor documentProcessor, TextCleaner textCleaner) {
        this.documentValidator = documentValidator;
        this.documentProcessor = documentProcessor;
        this.textCleaner = textCleaner;

    }

    public ProcessedDocument processDocument(MultipartFile file){
        documentValidator.validate(file);
        String extractText = documentProcessor.extractText(file);
        String cleanedText = textCleaner.clean(extractText);
        if(cleanedText.isBlank()){
            throw new IllegalArgumentException("The cleaned text is empty after processing the document: " + file.getOriginalFilename());
        }
        return new ProcessedDocument(file.getOriginalFilename(), file.getContentType(), cleanedText, cleanedText.length());
    }
}
