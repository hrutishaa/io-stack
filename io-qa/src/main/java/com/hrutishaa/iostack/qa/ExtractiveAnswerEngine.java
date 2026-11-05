package com.hrutishaa.iostack.qa;

import com.hrutishaa.iostack.context.ContextRanker;
import com.hrutishaa.iostack.context.MemoryItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ExtractiveAnswerEngine implements AnswerEngine {

    public static final String NAME = "extractive";

    private final ContextRanker ranker;

    public ExtractiveAnswerEngine() {
        this(new ContextRanker());
    }

    ExtractiveAnswerEngine(ContextRanker ranker) {
        this.ranker = ranker;
    }

    @Override
    public Answer answer(String question, List<MemoryItem> context, int examined) {
        record Hit(MemoryItem item, String sentence, double score) {
        }
        List<Hit> hits = new ArrayList<>();
        for (MemoryItem item : context) {
            for (String sentence : Sentences.split(item.text())) {
                double score = ranker.score(question, sentence);
                if (score > 0) {
                    hits.add(new Hit(item, sentence, score));
                }
            }
        }
        hits.sort(Comparator.comparingDouble(Hit::score).reversed()
                .thenComparing(hit -> hit.item().createdAt(), Comparator.reverseOrder()));
        if (hits.isEmpty()) {
            return Answer.unknown(question, examined, NAME);
        }
        List<Hit> top = hits.stream().limit(3).toList();
        Set<String> unique = new LinkedHashSet<>();
        List<Citation> citations = new ArrayList<>();
        Set<UUID> seen = new LinkedHashSet<>();
        for (Hit hit : top) {
            unique.add(hit.sentence());
            if (seen.add(hit.item().id())) {
                citations.add(new Citation(hit.item().id(), hit.item().kind(), hit.sentence(), hit.item().createdAt()));
            }
        }
        return new Answer(question, String.join(" ", unique), NAME, examined, citations);
    }
}
