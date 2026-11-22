package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.context.MemoryKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "memory_entries", indexes = {
        @Index(name = "idx_memory_session_created", columnList = "session_id, created_at")
})
public class MemoryEntryEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "session_id", length = 64, nullable = false)
    private String sessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", length = 16, nullable = false)
    private MemoryKind kind;

    @Column(name = "text", length = 8000, nullable = false)
    private String text;

    @Column(name = "attributes", length = 2000, nullable = false)
    private String attributes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected MemoryEntryEntity() {
    }

    public MemoryEntryEntity(
            String id,
            String sessionId,
            MemoryKind kind,
            String text,
            String attributes,
            Instant createdAt
    ) {
        this.id = id;
        this.sessionId = sessionId;
        this.kind = kind;
        this.text = text;
        this.attributes = attributes;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public MemoryKind getKind() {
        return kind;
    }

    public String getText() {
        return text;
    }

    public String getAttributes() {
        return attributes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
