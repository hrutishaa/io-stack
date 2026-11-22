package com.hrutishaa.iostack.qa;

import java.util.ArrayList;
import java.util.List;

final class Sentences {

    private Sentences() {
    }

    static List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String[] parts = text.split("(?<=[.!?])\\s+|\\n+");
        List<String> sentences = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                sentences.add(trimmed);
            }
        }
        if (sentences.isEmpty()) {
            sentences.add(text.trim());
        }
        return List.copyOf(sentences);
    }
}
