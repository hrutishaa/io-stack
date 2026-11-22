package com.hrutishaa.iostack.notes;

import java.util.List;

public record NoteDraft(String sessionId, String title, String body, List<String> tags) {
}
