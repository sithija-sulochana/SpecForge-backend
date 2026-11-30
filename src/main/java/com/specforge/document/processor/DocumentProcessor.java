package com.specforge.document.processor;

import org.springframework.web.multipart.MultipartFile;

public interface DocumentProcessor {
    String extractText(MultipartFile file);
}
