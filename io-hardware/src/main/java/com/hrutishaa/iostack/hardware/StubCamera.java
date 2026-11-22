package com.hrutishaa.iostack.hardware;

import java.time.Clock;

public final class StubCamera implements Camera {

    private final Clock clock;

    public StubCamera(Clock clock) {
        this.clock = clock;
    }

    @Override
    public DeviceStatus status() {
        return new DeviceStatus(
                "camera",
                "stub-camera",
                true,
                "No sensor is opened. A capture may carry embedded text or UTF-8 bytes instead of pixels.");
    }

    @Override
    public Frame grab(CaptureRequest request) {
        String label = request == null || request.label() == null || request.label().isBlank()
                ? "frame"
                : request.label().trim();
        String embedded = request == null || request.embeddedText() == null ? "" : request.embeddedText();
        return new Frame(label, embedded, null, clock.instant());
    }
}
