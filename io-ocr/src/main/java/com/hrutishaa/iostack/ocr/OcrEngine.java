package com.hrutishaa.iostack.ocr;

import com.hrutishaa.iostack.hardware.DeviceStatus;
import com.hrutishaa.iostack.hardware.Frame;

/**
 * Reads text from a camera frame. A glasses build would pass JPEG or YUV
 * bytes to an on-device OCR model. {@link StubOcrEngine} reads embedded text
 * or a UTF-8 payload so the pipeline runs without that model.
 */
public interface OcrEngine {

    DeviceStatus status();

    OcrRecognition recognize(Frame frame);
}
