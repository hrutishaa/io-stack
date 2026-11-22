package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.notes.Note;
import com.hrutishaa.iostack.notes.NoteStore;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class JpaNoteStore implements NoteStore {

    private final NoteRepository repository;

    public JpaNoteStore(NoteRepository repository) {
        this.repository = repository;
    }

    @Override
    public Note save(Note note) {
        repository.save(new NoteEntity(
                note.id().toString(),
                note.sessionId(),
                note.title(),
                note.body(),
                String.join(",", note.tags()),
                note.createdAt(),
                note.memoryId().toString()));
        return note;
    }

    @Override
    public Optional<Note> find(UUID id) {
        return repository.findById(id.toString()).map(JpaNoteStore::toNote);
    }

    @Override
    public List<Note> list(String sessionId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId, PageRequest.of(0, limit)).stream()
                .map(JpaNoteStore::toNote)
                .toList();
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

    private static Note toNote(NoteEntity entity) {
        List<String> tags = entity.getTags() == null || entity.getTags().isBlank()
                ? List.of()
                : Arrays.asList(entity.getTags().split(","));
        return new Note(
                UUID.fromString(entity.getId()),
                entity.getSessionId(),
                entity.getTitle(),
                entity.getBody(),
                tags,
                entity.getCreatedAt(),
                UUID.fromString(entity.getMemoryId()));
    }
}
