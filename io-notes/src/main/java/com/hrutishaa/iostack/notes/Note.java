package com.hrutishaa.iostack.notes;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Note(
        UUID id,
        String sessionId,
        String title,
        String body,
        List<String> tags,
        Instant createdAt,
        UUID memoryId
) {

    public Note {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
