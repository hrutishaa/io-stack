package com.hrutishaa.iostack.context;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Scores text against a question with word overlap. Matching is whole-word,
 * with a light prefix stem so "brings" still hits "bring". This is the offline
 * retrieval used by Q&amp;A and OCR search.
 */
public final class ContextRanker {

    private static final Set<String> STOP = Set.of(
            "a", "an", "the", "is", "are", "was", "were", "what", "when", "where", "who", "why", "how",
            "did", "do", "does", "i", "me", "my", "we", "our", "you", "your", "to", "of", "in", "on", "for",
            "and", "or", "it", "that", "this", "with", "about", "from", "at", "be", "been", "am", "as",
            "by", "if", "so", "just", "have", "has", "had", "will", "would", "can", "could", "should");

    public List<String> terms(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        LinkedHashSet<String> terms = new LinkedHashSet<>();
        for (String token : normalize(query).split(" ")) {
            if (token.length() < 2 || STOP.contains(token)) {
                continue;
            }
            terms.add(token);
        }
        return List.copyOf(terms);
    }

    public double score(String query, String text) {
        List<String> terms = terms(query);
        if (terms.isEmpty() || text == null || text.isBlank()) {
            return 0;
        }
        String haystack = normalize(text);
        int matched = 0;
        for (String term : terms) {
            if (matches(term, haystack)) {
                matched++;
            }
        }
        if (matched == 0) {
            return 0;
        }
        double score = matched;
        if (matched == terms.size()) {
            score += 0.5;
        }
        if (haystack.contains(String.join(" ", terms))) {
            score += 1.0;
        }
        return score;
    }

    public List<MemoryItem> top(String query, List<MemoryItem> items, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        record Scored(MemoryItem item, double score) {
        }
        List<Scored> scored = new ArrayList<>();
        for (MemoryItem item : items) {
            double value = score(query, item.text());
            if (value > 0) {
                scored.add(new Scored(item, value));
            }
        }
        scored.sort(Comparator.comparingDouble(Scored::score).reversed()
                .thenComparing(scoredItem -> scoredItem.item().createdAt(), Comparator.reverseOrder()));
        return scored.stream().limit(limit).map(Scored::item).toList();
    }

    static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
    }

    private static boolean matches(String term, String haystack) {
        for (String word : haystack.split(" ")) {
            if (!word.isEmpty() && (word.equals(term) || sharesStem(term, word))) {
                return true;
            }
        }
        return false;
    }

    private static boolean sharesStem(String left, String right) {
        String longer = left.length() >= right.length() ? left : right;
        String shorter = left.length() >= right.length() ? right : left;
        return shorter.length() >= 4 && longer.startsWith(shorter);
    }
}
