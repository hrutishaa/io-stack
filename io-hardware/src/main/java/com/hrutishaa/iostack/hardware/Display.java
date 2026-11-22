package com.hrutishaa.iostack.hardware;

import java.util.Optional;

/**
 * Short HUD card for a waveguide or birdbath display. {@link com.hrutishaa.iostack.hardware.InMemoryDisplay}
 * keeps the last card so the web demo can render it. A device driver would map the
 * same frame onto the glasses compositor.
 */
public interface Display {

    DeviceStatus status();

    void show(DisplayFrame frame);

    void clear();

    Optional<DisplayFrame> current();
}
