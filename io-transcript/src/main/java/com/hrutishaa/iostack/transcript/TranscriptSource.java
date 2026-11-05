package com.hrutishaa.iostack.transcript;

import com.hrutishaa.iostack.core.BadRequestException;
import java.util.Locale;

public enum TranscriptSource {
    MICROPHONE,
    UPLOAD,
    MANUAL;

    public static TranscriptSource parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return TranscriptSource.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("source must be microphone, upload, or manual");
        }
    }
}
