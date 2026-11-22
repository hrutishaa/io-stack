package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.ocr.OcrDocument;
import com.hrutishaa.iostack.ocr.OcrIndex;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class JpaOcrIndex implements OcrIndex {

    private final OcrDocumentRepository repository;

    public JpaOcrIndex(OcrDocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    public OcrDocument save(OcrDocument document) {
        repository.save(new OcrDocumentEntity(
                document.id().toString(),
                document.sessionId(),
                document.text(),
                document.label(),
                document.engine(),
                document.confidence(),
                document.capturedAt(),
                document.memoryId().toString()));
        return document;
    }

    @Override
    public List<OcrDocument> list(String sessionId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return repository.findBySessionIdOrderByCapturedAtDesc(sessionId, PageRequest.of(0, limit)).stream()
                .map(JpaOcrIndex::toDocument)
                .toList();
    }

    @Override
    public void deleteSession(String sessionId) {
        repository.deleteBySessionId(sessionId);
    }

    private static OcrDocument toDocument(OcrDocumentEntity entity) {
        return new OcrDocument(
                UUID.fromString(entity.getId()),
                entity.getSessionId(),
                entity.getText(),
                entity.getLabel(),
                entity.getEngine(),
                entity.getConfidence(),
                entity.getCapturedAt(),
                UUID.fromString(entity.getMemoryId()));
    }
}
