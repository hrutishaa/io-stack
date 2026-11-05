package com.hrutishaa.iostack.transcript;

import java.time.Instant;

public record TranscriptDraft(
        String sessionId,
        String text,
        Speaker speaker,
        TranscriptSource source,
        Double confidence,
        Instant startedAt,
        Instant endedAt
) {
}
