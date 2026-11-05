package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.transcript.Speaker;
import com.hrutishaa.iostack.transcript.Transcript;
import com.hrutishaa.iostack.transcript.TranscriptDraft;
import com.hrutishaa.iostack.transcript.TranscriptService;
import com.hrutishaa.iostack.transcript.TranscriptSource;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transcripts")
public class TranscriptController {

    private static final Logger log = LoggerFactory.getLogger(TranscriptController.class);

    private final TranscriptService transcripts;

    public TranscriptController(TranscriptService transcripts) {
        this.transcripts = transcripts;
    }

    public record TranscriptRequest(
            String sessionId,
            String text,
            String speaker,
            String source,
            Double confidence,
            Instant startedAt,
            Instant endedAt
    ) {
    }

    @PostMapping
    public ResponseEntity<Transcript> create(@RequestBody TranscriptRequest request) {
        Transcript saved = transcripts.ingest(new TranscriptDraft(
                request.sessionId(),
                request.text(),
                Speaker.parse(request.speaker()),
                TranscriptSource.parse(request.source()),
                request.confidence(),
                request.startedAt(),
                request.endedAt()));
        log.info("ingested transcript session={} chars={}", saved.sessionId(), saved.text().length());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ItemPage<Transcript> list(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) Integer limit
    ) {
        String session = SessionIds.normalize(sessionId);
        List<Transcript> items = transcripts.list(session, Requests.limit(limit));
        return new ItemPage<>(session, items);
    }
}
