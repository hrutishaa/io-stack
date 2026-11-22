package com.hrutishaa.iostack.context;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record MemoryItem(
        UUID id,
        String sessionId,
        MemoryKind kind,
        String text,
        Map<String, String> attributes,
        Instant createdAt
) {

    public MemoryItem {
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}
