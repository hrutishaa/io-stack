package com.hrutishaa.iostack.hardware;

/**
 * Glasses microphone. A device driver reads PCM from the headset mic array.
 * The demo stub does not open an audio device. It accepts text that a speech
 * recognizer would already have produced, so the rest of the stack can run
 * on a laptop.
 */
public interface Microphone {

    DeviceStatus status();

    AudioCapture capture(ListenRequest request);
}
