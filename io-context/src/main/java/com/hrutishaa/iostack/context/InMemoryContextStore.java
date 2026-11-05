package com.hrutishaa.iostack.context;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryContextStore implements ContextStore {

    private final List<MemoryItem> items = new CopyOnWriteArrayList<>();

    @Override
    public MemoryItem append(MemoryItem item) {
        items.add(item);
        return item;
    }

    @Override
    public Optional<MemoryItem> find(UUID id) {
        return items.stream().filter(item -> item.id().equals(id)).findFirst();
    }

    @Override
    public void delete(UUID id) {
        items.removeIf(item -> item.id().equals(id));
    }

    @Override
    public void deleteSession(String sessionId) {
        items.removeIf(item -> item.sessionId().equals(sessionId));
    }

    @Override
    public List<MemoryItem> recent(String sessionId, Instant sinceInclusive, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return items.stream()
                .filter(item -> item.sessionId().equals(sessionId))
                .filter(item -> !item.createdAt().isBefore(sinceInclusive))
                .sorted(Comparator.comparing(MemoryItem::createdAt).reversed())
                .limit(limit)
                .toList();
    }
}
