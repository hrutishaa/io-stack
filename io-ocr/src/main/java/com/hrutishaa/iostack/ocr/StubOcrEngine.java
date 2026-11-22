package com.hrutishaa.iostack.ocr;

import com.hrutishaa.iostack.core.BadRequestException;
import com.hrutishaa.iostack.hardware.DeviceStatus;
import com.hrutishaa.iostack.hardware.Frame;
import java.nio.charset.StandardCharsets;

public final class StubOcrEngine implements OcrEngine {

    public static final String NAME = "stub-ocr";

    @Override
    public DeviceStatus status() {
        return new DeviceStatus(
                "ocr-engine",
                NAME,
                true,
                "Reads embedded text or UTF-8 bytes. Replace with an OCR model before using real frames.");
    }

    @Override
    public OcrRecognition recognize(Frame frame) {
        if (frame != null && frame.embeddedText() != null && !frame.embeddedText().isBlank()) {
            return new OcrRecognition(frame.embeddedText().trim(), 0.99, NAME);
        }
        if (frame != null && frame.payload() != null && isMostlyText(frame.payload())) {
            String asText = new String(frame.payload(), StandardCharsets.UTF_8).trim();
            if (!asText.isBlank()) {
                return new OcrRecognition(asText, 0.8, NAME);
            }
        }
        throw new BadRequestException("camera frame contained no readable text");
    }

    /**
     * The byte path is a stand-in for a text file, not a JPEG. At least 90% of
     * the bytes must be printable ASCII, and at least one must be a letter or digit.
     */
    static boolean isMostlyText(byte[] payload) {
        if (payload == null || payload.length == 0) {
            return false;
        }
        int printable = 0;
        int meaningful = 0;
        for (byte value : payload) {
            int b = value & 0xff;
            boolean ascii = b == '\n' || b == '\t' || b == '\r' || (b >= 32 && b < 127);
            if (!ascii) {
                continue;
            }
            printable++;
            if ((b >= '0' && b <= '9') || (b >= 'A' && b <= 'Z') || (b >= 'a' && b <= 'z')) {
                meaningful++;
            }
        }
        return meaningful > 0 && printable * 10 >= payload.length * 9;
    }
}
