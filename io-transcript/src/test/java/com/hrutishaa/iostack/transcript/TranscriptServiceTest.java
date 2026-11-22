package com.hrutishaa.iostack.transcript;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hrutishaa.iostack.context.InMemoryContextStore;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.BadRequestException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TranscriptServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-05T15:00:00Z"), ZoneOffset.UTC);
    private final InMemoryContextStore context = new InMemoryContextStore();
    private final TranscriptService service = new TranscriptService(context, new InMemoryTranscriptLog(), clock);

    @Test
    void ingestAppendsATranscriptMemory() {
        Transcript saved = service.ingest(new TranscriptDraft(
                " demo ",
                "  Design review moved to Thursday. ",
                null,
                null,
                null,
                null,
                null));

        assertThat(saved.sessionId()).isEqualTo("demo");
        assertThat(saved.text()).isEqualTo("Design review moved to Thursday.");
        assertThat(saved.speaker()).isEqualTo(Speaker.UNKNOWN);
        assertThat(saved.source()).isEqualTo(TranscriptSource.MANUAL);
        assertThat(saved.confidence()).isEqualTo(1.0);
        assertThat(saved.endedAt()).isEqualTo(clock.instant());
        assertThat(context.find(saved.memoryId())).get().extracting(
                item -> item.kind(),
                item -> item.text()).containsExactly(MemoryKind.TRANSCRIPT, saved.text());
        assertThat(service.list("demo", 10)).containsExactly(saved);
    }

    @Test
    void rejectsBlankTextBadConfidenceAndInvertedTimes() {
        assertThatThrownBy(() -> service.ingest(new TranscriptDraft("demo", "  ", null, null, null, null, null)))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.ingest(new TranscriptDraft("demo", "hello", null, null, 2.0, null, null)))
                .isInstanceOf(BadRequestException.class);
        Instant start = clock.instant();
        assertThatThrownBy(() -> service.ingest(new TranscriptDraft(
                "demo", "hello", Speaker.USER, TranscriptSource.MICROPHONE, 0.5, start, start.minusSeconds(1))))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("endedAt is before startedAt");
    }
}
