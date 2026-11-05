package com.hrutishaa.iostack.core;

public final class TextChecks {

    public static final int MAX_TEXT = 8_000;

    private TextChecks() {
    }

    public static String required(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(field + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_TEXT) {
            throw new BadRequestException(field + " exceeds " + MAX_TEXT + " characters");
        }
        return trimmed;
    }

    public static String optional(String field, String value, int max) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() > max) {
            throw new BadRequestException(field + " exceeds " + max + " characters");
        }
        return trimmed;
    }
}
