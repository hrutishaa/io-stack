package com.hrutishaa.iostack.hardware;

import java.time.Instant;

public record Frame(String label, String embeddedText, byte[] payload, Instant capturedAt) {
}
