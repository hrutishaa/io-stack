package com.hrutishaa.iostack.transcript;

import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.BadRequestException;
import com.hrutishaa.iostack.core.Confidence;
import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.core.TextChecks;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TranscriptService {

    private final ContextStore context;
    private final TranscriptLog log;
    private final Clock clock;

    public TranscriptService(ContextStore context, TranscriptLog log, Clock clock) {
        this.context = context;
        this.log = log;
        this.clock = clock;
    }

    @Transactional
    public Transcript ingest(TranscriptDraft draft) {
        String sessionId = SessionIds.normalize(draft.sessionId());
        String text = TextChecks.required("text", draft.text());
        Speaker speaker = draft.speaker() == null ? Speaker.UNKNOWN : draft.speaker();
        TranscriptSource source = draft.source() == null ? TranscriptSource.MANUAL : draft.source();
        double confidence = Confidence.check(draft.confidence(), 1.0);
        Instant now = clock.instant();
        Instant startedAt = draft.startedAt() == null ? now : draft.startedAt();
        Instant endedAt = draft.endedAt() == null ? startedAt : draft.endedAt();
        if (endedAt.isBefore(startedAt)) {
            throw new BadRequestException("endedAt is before startedAt");
        }

        UUID id = UUID.randomUUID();
        UUID memoryId = UUID.randomUUID();
        context.append(new MemoryItem(
                memoryId,
                sessionId,
                MemoryKind.TRANSCRIPT,
                text,
                Map.of(
                        "speaker", speaker.name(),
                        "source", source.name(),
                        "transcriptId", id.toString()),
                endedAt));
        Transcript transcript = new Transcript(
                id, sessionId, text, speaker, source, confidence, startedAt, endedAt, memoryId);
        return log.append(transcript);
    }

    public List<Transcript> list(String sessionId, int limit) {
        return log.list(SessionIds.normalize(sessionId), limit);
    }

    @Transactional
    public void deleteSession(String sessionId) {
        log.deleteSession(SessionIds.normalize(sessionId));
    }
}
