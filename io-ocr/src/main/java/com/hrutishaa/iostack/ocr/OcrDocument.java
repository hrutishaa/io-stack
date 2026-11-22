package com.hrutishaa.iostack.ocr;

import java.time.Instant;
import java.util.UUID;

public record OcrDocument(
        UUID id,
        String sessionId,
        String text,
        String label,
        String engine,
        double confidence,
        Instant capturedAt,
        UUID memoryId
) {
}
