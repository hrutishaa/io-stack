package com.hrutishaa.iostack.notes;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryNoteStore implements NoteStore {

    private final List<Note> notes = new CopyOnWriteArrayList<>();

    @Override
    public Note save(Note note) {
        notes.add(note);
        return note;
    }

    @Override
    public Optional<Note> find(UUID id) {
        return notes.stream().filter(note -> note.id().equals(id)).findFirst();
    }

    @Override
    public List<Note> list(String sessionId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return notes.stream()
                .filter(note -> note.sessionId().equals(sessionId))
                .sorted(Comparator.comparing(Note::createdAt).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    public void delete(UUID id) {
        notes.removeIf(note -> note.id().equals(id));
    }

    @Override
    public void deleteSession(String sessionId) {
        notes.removeIf(note -> note.sessionId().equals(sessionId));
    }
}
