package com.hrutishaa.iostack.hardware;

import com.hrutishaa.iostack.core.TextChecks;
import java.time.Clock;

public final class StubMicrophone implements Microphone {

    private final Clock clock;

    public StubMicrophone(Clock clock) {
        this.clock = clock;
    }

    @Override
    public DeviceStatus status() {
        return new DeviceStatus(
                "microphone",
                "stub-microphone",
                true,
                "No physical mic is opened. Accepts recognized text in place of a PCM buffer.");
    }

    @Override
    public AudioCapture capture(ListenRequest request) {
        String text = TextChecks.required("text", request == null ? null : request.recognizedText());
        Double confidence = request.confidence();
        return new AudioCapture(text, confidence, clock.instant());
    }
}
