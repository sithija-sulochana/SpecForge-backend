package com.specforge.document.validation;

import com.specforge.document.exception.DocumentProcessingException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
@Component
public class DocumentValidator {
    private static final long MAX_FILE_SIZE = 5*1024*1024; // 5 MB
    public void validate(MultipartFile file){
        if(file == null || file.isEmpty()){
            throw new DocumentProcessingException("Uploaded file is empty or null.");
        }
        if(file.getSize() > MAX_FILE_SIZE){
            throw new DocumentProcessingException("Uploaded file exceeds the maximum allowed size of 5 MB.");
        }
       
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.trim().toLowerCase().endsWith(".txt")) {
            throw new DocumentProcessingException("Only TXT files are supported currently.");
        }
    }
}
