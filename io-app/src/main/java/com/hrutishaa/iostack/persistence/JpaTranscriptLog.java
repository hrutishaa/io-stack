package com.hrutishaa.iostack.persistence;

import com.hrutishaa.iostack.transcript.Transcript;
import com.hrutishaa.iostack.transcript.TranscriptLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class JpaTranscriptLog implements TranscriptLog {

    private final TranscriptRepository repository;

    public JpaTranscriptLog(TranscriptRepository repository) {
        this.repository = repository;
    }

    @Override
    public Transcript append(Transcript transcript) {
        repository.save(new TranscriptEntity(
                transcript.id().toString(),
                transcript.sessionId(),
                transcript.text(),
                transcript.speaker(),
                transcript.source(),
                transcript.confidence(),
                transcript.startedAt(),
                transcript.endedAt(),
                transcript.memoryId().toString()));
        return transcript;
    }

    @Override
    public List<Transcript> list(String sessionId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return repository.findBySessionIdOrderByEndedAtDesc(sessionId, PageRequest.of(0, limit)).stream()
                .map(JpaTranscriptLog::toTranscript)
                .toList();
    }

    @Override
    public void deleteSession(String sessionId) {
        repository.deleteBySessionId(sessionId);
    }

    private static Transcript toTranscript(TranscriptEntity entity) {
        return new Transcript(
                UUID.fromString(entity.getId()),
                entity.getSessionId(),
                entity.getText(),
                entity.getSpeaker(),
                entity.getSource(),
                entity.getConfidence(),
                entity.getStartedAt(),
                entity.getEndedAt(),
                UUID.fromString(entity.getMemoryId()));
    }
}
