package com.hrutishaa.iostack.notes;

import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.NotFoundException;
import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.core.Tags;
import com.hrutishaa.iostack.core.TextChecks;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {

    static final int SEARCH_WINDOW = 200;

    private final NoteStore notes;
    private final ContextStore context;
    private final Clock clock;

    public NoteService(NoteStore notes, ContextStore context, Clock clock) {
        this.notes = notes;
        this.context = context;
        this.clock = clock;
    }

    @Transactional
    public Note create(NoteDraft draft) {
        String sessionId = SessionIds.normalize(draft.sessionId());
        String body = TextChecks.required("body", draft.body());
        String title = TextChecks.optional("title", draft.title(), 120);
        if (title.isBlank()) {
            title = derivedTitle(body);
        }
        List<String> tags = Tags.normalize(draft.tags());
        UUID id = UUID.randomUUID();
        UUID memoryId = UUID.randomUUID();
        String memoryText = title + ". " + body;
        if (memoryText.length() > TextChecks.MAX_TEXT) {
            memoryText = memoryText.substring(0, TextChecks.MAX_TEXT);
        }
        context.append(new MemoryItem(
                memoryId,
                sessionId,
                MemoryKind.NOTE,
                memoryText,
                Map.of("noteId", id.toString(), "tags", String.join(",", tags)),
                clock.instant()));
        return notes.save(new Note(id, sessionId, title, body, tags, clock.instant(), memoryId));
    }

    public Note get(UUID id) {
        return notes.find(id).orElseThrow(() -> new NotFoundException("note not found"));
    }

    public List<Note> search(String sessionId, String query, String tag, int limit) {
        String session = SessionIds.normalize(sessionId);
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String wanted = tag == null || tag.isBlank() ? "" : tag.trim().toLowerCase(Locale.ROOT);
        return notes.list(session, SEARCH_WINDOW).stream()
                .filter(note -> wanted.isEmpty() || note.tags().contains(wanted))
                .filter(note -> needle.isEmpty()
                        || note.title().toLowerCase(Locale.ROOT).contains(needle)
                        || note.body().toLowerCase(Locale.ROOT).contains(needle))
                .limit(Math.max(limit, 0))
                .toList();
    }

    @Transactional
    public void delete(UUID id) {
        Note note = get(id);
        notes.delete(note.id());
        context.delete(note.memoryId());
    }

    @Transactional
    public void deleteSession(String sessionId) {
        notes.deleteSession(SessionIds.normalize(sessionId));
    }

    private static String derivedTitle(String body) {
        String line = body.lines().findFirst().orElse(body);
        if (line.length() <= 80) {
            return line;
        }
        return line.substring(0, 79).trim() + "…";
    }
}
