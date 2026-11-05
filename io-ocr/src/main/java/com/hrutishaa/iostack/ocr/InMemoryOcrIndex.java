package com.hrutishaa.iostack.ocr;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryOcrIndex implements OcrIndex {

    private final List<OcrDocument> documents = new CopyOnWriteArrayList<>();

    @Override
    public OcrDocument save(OcrDocument document) {
        documents.add(document);
        return document;
    }

    @Override
    public List<OcrDocument> list(String sessionId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return documents.stream()
                .filter(document -> document.sessionId().equals(sessionId))
                .sorted(Comparator.comparing(OcrDocument::capturedAt).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    public void deleteSession(String sessionId) {
        documents.removeIf(document -> document.sessionId().equals(sessionId));
    }
}
