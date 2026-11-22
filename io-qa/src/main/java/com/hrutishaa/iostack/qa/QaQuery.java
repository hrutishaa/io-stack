package com.hrutishaa.iostack.qa;

import java.time.Duration;

public record QaQuery(
        String sessionId,
        String question,
        Duration window,
        int maxItems,
        int maxContext
) {
}
