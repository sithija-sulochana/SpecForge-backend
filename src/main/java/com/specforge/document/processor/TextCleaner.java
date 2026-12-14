package com.specforge.document.processor;

import org.springframework.stereotype.Component;

@Component
public class TextCleaner {
    public String clean(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        text = text.replace("\r\n", "\n")
                .replace("\r", "\n");

        text = text.replaceAll("[ \\t]+(?=\\n)", "");

        text = text.replaceAll("\n{3,}", "\n\n");

        text = text.strip();

        return text;
    }
}
