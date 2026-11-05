package com.hrutishaa.iostack.hardware;

/**
 * Turns a microphone capture into text. The demo implementation passes
 * recognized text through. A glasses build would call an on-device or
 * phone ASR model with the PCM buffer.
 */
public interface SpeechRecognizer {

    DeviceStatus status();

    Recognition recognize(AudioCapture audio);
}
