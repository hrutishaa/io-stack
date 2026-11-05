package com.hrutishaa.iostack.hardware;

import java.time.Instant;
import java.util.List;

public record DisplayFrame(String title, String body, List<String> footer, Instant shownAt) {

    public DisplayFrame {
        title = title == null ? "" : title;
        body = body == null ? "" : body;
        footer = footer == null ? List.of() : List.copyOf(footer);
    }
}
