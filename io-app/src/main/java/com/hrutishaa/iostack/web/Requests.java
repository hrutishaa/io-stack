package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.core.BadRequestException;
import java.time.Duration;
import java.util.UUID;

public final class Requests {

    private Requests() {
    }

    public static int limit(Integer limit) {
        int value = limit == null ? 20 : limit;
        if (value < 1 || value > 100) {
            throw new BadRequestException("limit must be between 1 and 100");
        }
        return value;
    }

    public static Duration window(Integer minutes, int defaultMinutes) {
        int value = minutes == null ? defaultMinutes : minutes;
        if (value < 1 || value > 7 * 24 * 60) {
            throw new BadRequestException("windowMinutes must be between 1 and 10080");
        }
        return Duration.ofMinutes(value);
    }

    public static UUID id(String raw) {
        try {
            return UUID.fromString(raw);
        } catch (RuntimeException ex) {
            throw new BadRequestException("id must be a UUID");
        }
    }
}
