package com.hrutishaa.iostack.hardware;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public final class InMemoryDisplay implements Display {

    private final AtomicReference<DisplayFrame> current = new AtomicReference<>();

    @Override
    public DeviceStatus status() {
        return new DeviceStatus(
                "display",
                "in-memory-display",
                true,
                "Holds the last HUD card. A glasses driver would push this frame to the waveguide.");
    }

    @Override
    public void show(DisplayFrame frame) {
        current.set(frame);
    }

    @Override
    public void clear() {
        current.set(null);
    }

    @Override
    public Optional<DisplayFrame> current() {
        return Optional.ofNullable(current.get());
    }
}
