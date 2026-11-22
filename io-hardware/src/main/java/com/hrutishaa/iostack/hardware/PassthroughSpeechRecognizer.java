package com.hrutishaa.iostack.hardware;

import com.hrutishaa.iostack.core.Confidence;

public final class PassthroughSpeechRecognizer implements SpeechRecognizer {

    @Override
    public DeviceStatus status() {
        return new DeviceStatus(
                "speech-recognizer",
                "passthrough-asr",
                true,
                "Returns text already carried by the capture. Replace with an ASR model for real audio.");
    }

    @Override
    public Recognition recognize(AudioCapture audio) {
        double confidence = Confidence.check(audio.confidence(), 1.0);
        return new Recognition(audio.recognizedText(), confidence);
    }
}
