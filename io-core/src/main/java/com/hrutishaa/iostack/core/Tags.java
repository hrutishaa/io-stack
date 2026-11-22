package com.hrutishaa.iostack.core;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Tags {

    private static final Pattern VALID = Pattern.compile("[a-z0-9][a-z0-9-]{0,31}");
    private static final int MAX_TAGS = 8;

    private Tags() {
    }

    public static List<String> normalize(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<String> tags = new LinkedHashSet<>();
        for (String tag : raw) {
            if (tag == null || tag.isBlank()) {
                continue;
            }
            String normalized = tag.trim().toLowerCase(Locale.ROOT);
            if (!VALID.matcher(normalized).matches()) {
                throw new BadRequestException("tag must match [a-z0-9][a-z0-9-]{0,31}");
            }
            tags.add(normalized);
            if (tags.size() > MAX_TAGS) {
                throw new BadRequestException("at most " + MAX_TAGS + " tags");
            }
        }
        return List.copyOf(tags);
    }
}
