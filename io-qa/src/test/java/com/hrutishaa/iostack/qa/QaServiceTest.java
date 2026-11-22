package com.hrutishaa.iostack.qa;

import static org.assertj.core.api.Assertions.assertThat;

import com.hrutishaa.iostack.context.InMemoryContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.context.MemoryKind;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class QaServiceTest {

    private final Instant now = Instant.parse("2026-11-05T18:00:00Z");
    private final Clock clock = Clock.fixed(now, ZoneOffset.UTC);
    private final InMemoryContextStore store = new InMemoryContextStore();
    private final QaService service = new QaService(store, new ExtractiveAnswerEngine(), clock);

    @Test
    void answersFromTheMatchingSentenceAndIgnoresStaleContext() {
        remember(MemoryKind.TRANSCRIPT, "Design review moved to Thursday at 3pm in studio B.", now.minus(Duration.ofMinutes(20)));
        remember(MemoryKind.TRANSCRIPT, "Priya will bring the waveguide prototype.", now.minus(Duration.ofMinutes(18)));
        remember(MemoryKind.NOTE, "Before Thursday. Send Priya the occlusion study before Thursday.", now.minus(Duration.ofMinutes(10)));
        remember(MemoryKind.OCR, "Studio B — capacity 8 — display cart 2", now.minus(Duration.ofMinutes(5)));
        remember(MemoryKind.TRANSCRIPT, "Yesterday's all-hands was cancelled.", now.minus(Duration.ofHours(5)));

        Answer answer = service.ask(new QaQuery(
                "demo",
                "When is the design review and where is it?",
                Duration.ofHours(2),
                200,
                8));

        assertThat(answer.engine()).isEqualTo(ExtractiveAnswerEngine.NAME);
        assertThat(answer.text()).contains("Thursday at 3pm").contains("studio B");
        assertThat(answer.examined()).isEqualTo(4);
        assertThat(answer.citations()).isNotEmpty();
        assertThat(answer.text()).doesNotContain("all-hands");
    }

    @Test
    void saysWhenRecentContextHasNoOverlap() {
        remember(MemoryKind.TRANSCRIPT, "Design review moved to Thursday at 3pm in studio B.", now.minus(Duration.ofMinutes(5)));
        Answer answer = service.ask(new QaQuery("demo", "what is the wifi password?", Duration.ofHours(2), 50, 5));
        assertThat(answer.text()).isEqualTo("Nothing in recent context answers that yet.");
        assertThat(answer.citations()).isEmpty();
        assertThat(answer.examined()).isEqualTo(1);
    }

    @Test
    void stemMatchFindsWhoBringsThePrototype() {
        remember(MemoryKind.TRANSCRIPT, "Priya will bring the waveguide prototype.", now.minus(Duration.ofMinutes(2)));
        Answer answer = service.ask(new QaQuery("demo", "who brings the prototype?", Duration.ofMinutes(30), 20, 5));
        assertThat(answer.text()).contains("Priya").contains("prototype");
    }

    private void remember(MemoryKind kind, String text, Instant createdAt) {
        store.append(new MemoryItem(UUID.randomUUID(), "demo", kind, text, Map.of(), createdAt));
    }
}
