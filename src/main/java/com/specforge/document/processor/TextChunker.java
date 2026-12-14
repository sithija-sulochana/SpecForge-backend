package com.specforge.document.processor;

import com.specforge.document.dto.TextChunk;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {
    private static final int CHUNK_SIZE = 1000;
    private static final int OVERLAP = 150;

    public List<TextChunk> chunk(String text){
        if(text == null || text.isBlank()){
            return List.of();
        }
        List<TextChunk> chunks = new ArrayList<>();
        int start = 0;
        int index = 0;
        while (start < text.length()) {

            int end = Math.min(start + CHUNK_SIZE, text.length());

            String content = text.substring(start, end);

            chunks.add(new TextChunk(index, content));

            if (end == text.length()) {
                break;
            }

            start = end - OVERLAP;
            index++;
        }

        return chunks;

    }
}
