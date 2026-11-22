package com.hrutishaa.iostack.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "notes", indexes = {
        @Index(name = "idx_note_session_created", columnList = "session_id, created_at")
})
public class NoteEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "session_id", length = 64, nullable = false)
    private String sessionId;

    @Column(name = "title", length = 120, nullable = false)
    private String title;

    @Column(name = "body", length = 8000, nullable = false)
    private String body;

    @Column(name = "tags", length = 400, nullable = false)
    private String tags;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "memory_id", length = 36, nullable = false)
    private String memoryId;

    protected NoteEntity() {
    }

    public NoteEntity(
            String id,
            String sessionId,
            String title,
            String body,
            String tags,
            Instant createdAt,
            String memoryId
    ) {
        this.id = id;
        this.sessionId = sessionId;
        this.title = title;
        this.body = body;
        this.tags = tags;
        this.createdAt = createdAt;
        this.memoryId = memoryId;
    }

    public String getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public String getTags() {
        return tags;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getMemoryId() {
        return memoryId;
    }
}
