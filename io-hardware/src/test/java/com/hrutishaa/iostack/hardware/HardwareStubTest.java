package com.hrutishaa.iostack.hardware;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hrutishaa.iostack.core.BadRequestException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class HardwareStubTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-05T12:00:00Z"), ZoneOffset.UTC);

    @Test
    void microphonePackagesRecognizedTextWithoutOpeningAudio() {
        StubMicrophone microphone = new StubMicrophone(clock);
        AudioCapture capture = microphone.capture(new ListenRequest("  standup at 10  ", 0.9));

        assertThat(capture.recognizedText()).isEqualTo("standup at 10");
        assertThat(capture.confidence()).isEqualTo(0.9);
        assertThat(capture.capturedAt()).isEqualTo(clock.instant());
        assertThat(microphone.status().available()).isTrue();
        assertThat(microphone.status().name()).isEqualTo("stub-microphone");
    }

    @Test
    void microphoneRejectsBlankText() {
        StubMicrophone microphone = new StubMicrophone(clock);
        assertThatThrownBy(() -> microphone.capture(new ListenRequest("  ", null)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void recognizerPassesCaptureTextThrough() {
        Recognition recognition = new PassthroughSpeechRecognizer()
                .recognize(new AudioCapture("hello", null, clock.instant()));
        assertThat(recognition.text()).isEqualTo("hello");
        assertThat(recognition.confidence()).isEqualTo(1.0);
    }

    @Test
    void cameraForwardsEmbeddedTextAsTheFrame() {
        Frame frame = new StubCamera(clock).grab(new CaptureRequest("laptop", "Invoice 42"));
        assertThat(frame.label()).isEqualTo("laptop");
        assertThat(frame.embeddedText()).isEqualTo("Invoice 42");
        assertThat(frame.payload()).isNull();
    }

    @Test
    void displayKeepsTheLatestCardAndCanClearIt() {
        InMemoryDisplay display = new InMemoryDisplay();
        assertThat(display.current()).isEmpty();

        DisplayFrame card = new DisplayFrame("Answer", "Thursday at 3pm", java.util.List.of("TRANSCRIPT"), clock.instant());
        display.show(card);
        assertThat(display.current()).contains(card);

        display.clear();
        assertThat(display.current()).isEmpty();
        assertThat(display.status().role()).isEqualTo("display");
    }
}
