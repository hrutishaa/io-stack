package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.hud.Hud;
import com.hrutishaa.iostack.notes.Note;
import com.hrutishaa.iostack.notes.NoteDraft;
import com.hrutishaa.iostack.notes.NoteService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {

    private static final Logger log = LoggerFactory.getLogger(NoteController.class);

    private final NoteService notes;
    private final Hud hud;

    public NoteController(NoteService notes, Hud hud) {
        this.notes = notes;
        this.hud = hud;
    }

    public record NoteRequest(String sessionId, String title, String body, List<String> tags) {
    }

    @PostMapping
    public ResponseEntity<Note> create(@RequestBody NoteRequest request) {
        Note note = notes.create(new NoteDraft(request.sessionId(), request.title(), request.body(), request.tags()));
        hud.note(note);
        log.info("captured note session={} chars={}", note.sessionId(), note.body().length());
        return ResponseEntity.status(HttpStatus.CREATED).body(note);
    }

    @GetMapping
    public ItemPage<Note> search(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Integer limit
    ) {
        String session = SessionIds.normalize(sessionId);
        return new ItemPage<>(session, notes.search(session, q, tag, Requests.limit(limit)));
    }

    @GetMapping("/{id}")
    public Note get(@PathVariable String id) {
        return notes.get(Requests.id(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        notes.delete(Requests.id(id));
        return ResponseEntity.noContent().build();
    }
}
