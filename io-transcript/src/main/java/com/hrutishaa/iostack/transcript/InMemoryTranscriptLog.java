package com.hrutishaa.iostack.transcript;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryTranscriptLog implements TranscriptLog {

    private final List<Transcript> transcripts = new CopyOnWriteArrayList<>();

    @Override
    public Transcript append(Transcript transcript) {
        transcripts.add(transcript);
        return transcript;
    }

    @Override
    public List<Transcript> list(String sessionId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return transcripts.stream()
                .filter(transcript -> transcript.sessionId().equals(sessionId))
                .sorted(Comparator.comparing(Transcript::endedAt).reversed())
                .limit(limit)
                .toList();
    }

    @Override
    public void deleteSession(String sessionId) {
        transcripts.removeIf(transcript -> transcript.sessionId().equals(sessionId));
    }
}
