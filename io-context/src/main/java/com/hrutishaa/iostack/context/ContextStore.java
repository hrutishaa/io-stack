package com.hrutishaa.iostack.context;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContextStore {

    MemoryItem append(MemoryItem item);

    Optional<MemoryItem> find(UUID id);

    void delete(UUID id);

    void deleteSession(String sessionId);

    List<MemoryItem> recent(String sessionId, Instant sinceInclusive, int limit);
}
