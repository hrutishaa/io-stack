package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.capture.CaptureService;
import com.hrutishaa.iostack.hardware.DeviceStatus;
import com.hrutishaa.iostack.hardware.Display;
import com.hrutishaa.iostack.hardware.DisplayFrame;
import com.hrutishaa.iostack.hardware.Microphone;
import com.hrutishaa.iostack.hardware.SpeechRecognizer;
import com.hrutishaa.iostack.hardware.Camera;
import com.hrutishaa.iostack.ocr.OcrEngine;
import com.hrutishaa.iostack.transcript.Speaker;
import com.hrutishaa.iostack.transcript.Transcript;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hardware")
public class HardwareController {

    private final Microphone microphone;
    private final SpeechRecognizer recognizer;
    private final Camera camera;
    private final Display display;
    private final OcrEngine ocrEngine;
    private final CaptureService capture;

    public HardwareController(
            Microphone microphone,
            SpeechRecognizer recognizer,
            Camera camera,
            Display display,
            OcrEngine ocrEngine,
            CaptureService capture
    ) {
        this.microphone = microphone;
        this.recognizer = recognizer;
        this.camera = camera;
        this.display = display;
        this.ocrEngine = ocrEngine;
        this.capture = capture;
    }

    public record MicRequest(String sessionId, String text, String speaker, Double confidence) {
    }

    public record DisplayResponse(
            boolean present,
            String title,
            String body,
            List<String> footer,
            Instant shownAt
    ) {
        static DisplayResponse from(Optional<DisplayFrame> frame) {
            if (frame.isEmpty()) {
                return new DisplayResponse(false, "", "", List.of(), null);
            }
            DisplayFrame card = frame.get();
            return new DisplayResponse(true, card.title(), card.body(), card.footer(), card.shownAt());
        }
    }

    public record HardwareStatus(List<DeviceStatus> devices) {
    }

    @GetMapping("/status")
    public HardwareStatus status() {
        return new HardwareStatus(List.of(
                microphone.status(),
                recognizer.status(),
                camera.status(),
                display.status(),
                ocrEngine.status()));
    }

    @PostMapping("/mic/capture")
    public ResponseEntity<Transcript> listen(@RequestBody MicRequest request) {
        Transcript transcript = capture.listen(
                request.sessionId(),
                request.text(),
                Speaker.parse(request.speaker()),
                request.confidence());
        return ResponseEntity.status(HttpStatus.CREATED).body(transcript);
    }

    @GetMapping("/display")
    public DisplayResponse display() {
        return DisplayResponse.from(display.current());
    }

    @PostMapping("/display/clear")
    public ResponseEntity<Void> clear() {
        display.clear();
        return ResponseEntity.noContent().build();
    }
}
