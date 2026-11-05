package com.hrutishaa.iostack.hardware;

import java.time.Instant;

public record AudioCapture(String recognizedText, Double confidence, Instant capturedAt) {
}
