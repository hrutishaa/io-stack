package com.hrutishaa.iostack.core;

import java.util.regex.Pattern;

public final class SessionIds {

    public static final String DEFAULT = "default";

    private static final Pattern VALID = Pattern.compile("[A-Za-z0-9._:-]{1,64}");

    private SessionIds() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT;
        }
        String trimmed = raw.trim();
        if (!VALID.matcher(trimmed).matches()) {
            throw new BadRequestException("sessionId must match [A-Za-z0-9._:-]{1,64}");
        }
        return trimmed;
    }
}
