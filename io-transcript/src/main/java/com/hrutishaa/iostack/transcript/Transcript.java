package com.hrutishaa.iostack.transcript;

import java.time.Instant;
import java.util.UUID;

public record Transcript(
        UUID id,
        String sessionId,
        String text,
        Speaker speaker,
        TranscriptSource source,
        double confidence,
        Instant startedAt,
        Instant endedAt,
        UUID memoryId
) {
}
