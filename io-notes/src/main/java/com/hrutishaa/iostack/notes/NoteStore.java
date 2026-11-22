package com.hrutishaa.iostack.notes;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteStore {

    Note save(Note note);

    Optional<Note> find(UUID id);

    List<Note> list(String sessionId, int limit);

    void delete(UUID id);

    void deleteSession(String sessionId);
}
