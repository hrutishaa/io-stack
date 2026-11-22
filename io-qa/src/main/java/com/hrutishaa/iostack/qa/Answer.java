package com.hrutishaa.iostack.qa;

import java.util.List;

public record Answer(
        String question,
        String text,
        String engine,
        int examined,
        List<Citation> citations
) {

    public Answer {
        citations = citations == null ? List.of() : List.copyOf(citations);
    }

    public static Answer unknown(String question, int examined, String engine) {
        return new Answer(question, "Nothing in recent context answers that yet.", engine, examined, List.of());
    }
}
