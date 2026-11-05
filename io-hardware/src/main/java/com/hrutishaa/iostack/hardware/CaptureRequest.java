package com.hrutishaa.iostack.hardware;

/**
 * Demo stand-in for a camera frame. {@code embeddedText} is the text a real
 * OCR model would read from pixels. A device driver leaves it blank and fills
 * {@link Frame#payload()} with image bytes instead.
 */
public record CaptureRequest(String label, String embeddedText) {
}
