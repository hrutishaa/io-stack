package com.hrutishaa.iostack.transcript;

import com.hrutishaa.iostack.core.BadRequestException;
import java.util.Locale;

public enum Speaker {
    USER,
    OTHER,
    UNKNOWN;

    public static Speaker parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Speaker.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("speaker must be user, other, or unknown");
        }
    }
}
