package com.hrutishaa.iostack.qa;

import com.hrutishaa.iostack.context.MemoryKind;
import java.time.Instant;
import java.util.UUID;

public record Citation(UUID memoryId, MemoryKind kind, String excerpt, Instant createdAt) {
}
