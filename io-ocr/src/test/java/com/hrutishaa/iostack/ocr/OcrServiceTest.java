package com.hrutishaa.iostack.ocr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hrutishaa.iostack.context.InMemoryContextStore;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.BadRequestException;
import com.hrutishaa.iostack.hardware.Frame;
import com.hrutishaa.iostack.hardware.StubCamera;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class OcrServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-05T17:00:00Z"), ZoneOffset.UTC);
    private final InMemoryContextStore context = new InMemoryContextStore();
    private final OcrService service = new OcrService(
            new InMemoryOcrIndex(),
            context,
            new StubCamera(clock),
            new StubOcrEngine(),
            clock);

    @Test
    void stubEngineReadsEmbeddedTextAndUtf8AndRejectsBinary() {
        StubOcrEngine engine = new StubOcrEngine();
        assertThat(engine.recognize(new Frame("screen", "  Studio B  ", null, clock.instant())).text())
                .isEqualTo("Studio B");
        assertThat(engine.recognize(new Frame(
                "screen",
                " ",
                "display cart 2".getBytes(StandardCharsets.UTF_8),
                clock.instant())).text()).isEqualTo("display cart 2");
        assertThatThrownBy(() -> engine.recognize(new Frame(
                "screen",
                "",
                new byte[] {0x00, 0x01, 0x02, (byte) 0xff},
                clock.instant()))).isInstanceOf(BadRequestException.class);
    }

    @Test
    void captureIndexesTextAndSearchFindsIt() {
        OcrDocument document = service.capture("demo", "laptop", "Studio B — capacity 8 — display cart 2");
        assertThat(document.engine()).isEqualTo(StubOcrEngine.NAME);
        assertThat(document.label()).isEqualTo("laptop");
        assertThat(context.find(document.memoryId())).get().extracting(item -> item.kind()).isEqualTo(MemoryKind.OCR);
        assertThat(service.search("demo", "cart", 5)).containsExactly(document);
        assertThat(service.search("other", "cart", 5)).isEmpty();
    }

    @Test
    void directIngestUsesTheExternalEngineName() {
        OcrDocument document = service.ingest(new OcrDraft("demo", "Q3 revenue 4.2M", "slide", null, null));
        assertThat(document.engine()).isEqualTo("external");
        assertThat(service.list("demo", 10)).containsExactly(document);
    }
}
