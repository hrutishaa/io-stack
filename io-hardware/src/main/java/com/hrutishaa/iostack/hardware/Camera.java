package com.hrutishaa.iostack.hardware;

/**
 * World-facing or screen-facing camera. A device driver fills {@link Frame#payload()}
 * with JPEG or YUV bytes. The demo stub forwards {@link CaptureRequest#embeddedText()}
 * so OCR can be exercised without a sensor.
 */
public interface Camera {

    DeviceStatus status();

    Frame grab(CaptureRequest request);
}
