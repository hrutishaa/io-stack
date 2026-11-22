package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.transcript.Speaker;
import com.hrutishaa.iostack.transcript.TranscriptSource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "transcripts", indexes = {
        @Index(name = "idx_transcript_session_ended", columnList = "session_id, ended_at")
})
public class TranscriptEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "session_id", length = 64, nullable = false)
    private String sessionId;

    @Column(name = "text", length = 8000, nullable = false)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "speaker", length = 16, nullable = false)
    private Speaker speaker;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 16, nullable = false)
    private TranscriptSource source;

    @Column(name = "confidence", nullable = false)
    private double confidence;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at", nullable = false)
    private Instant endedAt;

    @Column(name = "memory_id", length = 36, nullable = false)
    private String memoryId;

    protected TranscriptEntity() {
    }

    public TranscriptEntity(
            String id,
            String sessionId,
            String text,
            Speaker speaker,
            TranscriptSource source,
            double confidence,
            Instant startedAt,
            Instant endedAt,
            String memoryId
    ) {
        this.id = id;
        this.sessionId = sessionId;
        this.text = text;
        this.speaker = speaker;
        this.source = source;
        this.confidence = confidence;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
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

    public Speaker getSpeaker() {
        return speaker;
    }

    public TranscriptSource getSource() {
        return source;
    }

    public double getConfidence() {
        return confidence;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public String getMemoryId() {
        return memoryId;
    }
}
