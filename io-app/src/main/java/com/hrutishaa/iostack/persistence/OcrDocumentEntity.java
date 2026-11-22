package com.hrutishaa.iostack.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ocr_documents", indexes = {
        @Index(name = "idx_ocr_session_captured", columnList = "session_id, captured_at")
})
public class OcrDocumentEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "session_id", length = 64, nullable = false)
    private String sessionId;

    @Column(name = "text", length = 8000, nullable = false)
    private String text;

    @Column(name = "label", length = 120, nullable = false)
    private String label;

    @Column(name = "engine", length = 64, nullable = false)
    private String engine;

    @Column(name = "confidence", nullable = false)
    private double confidence;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @Column(name = "memory_id", length = 36, nullable = false)
    private String memoryId;

    protected OcrDocumentEntity() {
    }

    public OcrDocumentEntity(
            String id,
            String sessionId,
            String text,
            String label,
            String engine,
            double confidence,
            Instant capturedAt,
            String memoryId
    ) {
        this.id = id;
        this.sessionId = sessionId;
        this.text = text;
        this.label = label;
        this.engine = engine;
        this.confidence = confidence;
        this.capturedAt = capturedAt;
        this.memoryId = memoryId;
    }

    public String getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getText() {
        return text;
    }

    public String getLabel() {
        return label;
    }

    public String getEngine() {
        return engine;
    }

    public double getConfidence() {
        return confidence;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }

    public String getMemoryId() {
        return memoryId;
    }
}
