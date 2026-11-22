package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class JpaContextStore implements ContextStore {

    private final MemoryRepository repository;

    public JpaContextStore(MemoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public MemoryItem append(MemoryItem item) {
        repository.save(new MemoryEntryEntity(
                item.id().toString(),
                item.sessionId(),
                item.kind(),
                item.text(),
                Attributes.encode(item.attributes()),
                item.createdAt()));
        return item;
    }

    @Override
    public Optional<MemoryItem> find(UUID id) {
        return repository.findById(id.toString()).map(JpaContextStore::toItem);
    }

    @Override
    public void delete(UUID id) {
        if (repository.existsById(id.toString())) {
            repository.deleteById(id.toString());
        }
    }

    @Override
    public void deleteSession(String sessionId) {
        repository.deleteBySessionId(sessionId);
    }

    @Override
    public List<MemoryItem> recent(String sessionId, Instant sinceInclusive, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return repository.findRecent(sessionId, sinceInclusive, PageRequest.of(0, limit)).stream()
                .map(JpaContextStore::toItem)
                .toList();
    }

    private static MemoryItem toItem(MemoryEntryEntity entity) {
        return new MemoryItem(
                UUID.fromString(entity.getId()),
                entity.getSessionId(),
                entity.getKind(),
                entity.getText(),
                Attributes.decode(entity.getAttributes()),
                entity.getCreatedAt());
    }
}
