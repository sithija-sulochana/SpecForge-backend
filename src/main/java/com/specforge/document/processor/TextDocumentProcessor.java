package com.specforge.document.processor;

import com.specforge.document.exception.DocumentProcessingException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class TextDocumentProcessor implements DocumentProcessor{

    @Override
    public String extractText(MultipartFile file) {
        try{

            return new String(file.getBytes(), StandardCharsets.UTF_8);
        }catch (IOException e){
            throw new DocumentProcessingException("Failed to extract text from the document: " + file.getOriginalFilename(), e);
        }
    }
}
