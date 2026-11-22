package com.hrutishaa.iostack.context;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContextMemoryTest {

    @Test
    void recentIsSessionScopedNewestFirstAndInclusiveOfTheBoundary() {
        InMemoryContextStore store = new InMemoryContextStore();
        Instant t0 = Instant.parse("2026-11-05T10:00:00Z");
        Instant t1 = Instant.parse("2026-11-05T11:00:00Z");
        Instant t2 = Instant.parse("2026-11-05T12:00:00Z");
        store.append(item("other", "ignore me", t2));
        MemoryItem older = store.append(item("demo", "older", t0));
        MemoryItem newer = store.append(item("demo", "newer", t2));
        store.append(item("demo", "middle", t1));

        assertThat(store.recent("demo", t0, 2)).containsExactly(newer, store.find(middleId(store)).orElseThrow());
        assertThat(store.recent("demo", t1, 10)).extracting(MemoryItem::text).containsExactly("newer", "middle");
        assertThat(store.recent("demo", t0, 10)).extracting(MemoryItem::text).contains("older");
        assertThat(older.text()).isEqualTo("older");
    }

    @Test
    void deleteRemovesOneItemAndDeleteSessionClearsTheRest() {
        InMemoryContextStore store = new InMemoryContextStore();
        MemoryItem keep = store.append(item("demo", "keep", Instant.parse("2026-11-05T12:00:00Z")));
        MemoryItem drop = store.append(item("demo", "drop", Instant.parse("2026-11-05T12:01:00Z")));
        store.append(item("other", "elsewhere", Instant.parse("2026-11-05T12:02:00Z")));

        store.delete(drop.id());
        assertThat(store.find(drop.id())).isEmpty();
        assertThat(store.find(keep.id())).isPresent();

        store.deleteSession("demo");
        assertThat(store.recent("demo", Instant.EPOCH, 10)).isEmpty();
        assertThat(store.recent("other", Instant.EPOCH, 10)).hasSize(1);
    }

    @Test
    void rankerPrefersFullOverlapAndANewerTie() {
        ContextRanker ranker = new ContextRanker();
        assertThat(ranker.terms("When is the design review?"))
                .containsExactly("design", "review");

        MemoryItem weak = item("demo", "The design draft is late.", Instant.parse("2026-11-05T12:00:00Z"));
        MemoryItem older = item("demo", "Design review moved to Thursday.", Instant.parse("2026-11-05T11:00:00Z"));
        MemoryItem newer = item("demo", "Design review is in studio B.", Instant.parse("2026-11-05T12:30:00Z"));
        MemoryItem none = item("demo", "Bring a charger.", Instant.parse("2026-11-05T12:40:00Z"));

        assertThat(ranker.score("who brings the prototype", "Priya will bring the waveguide prototype."))
                .isGreaterThan(0);
        assertThat(ranker.top("When is the design review?", java.util.List.of(weak, older, newer, none), 2))
                .containsExactly(newer, older);
    }

    private static MemoryItem item(String session, String text, Instant createdAt) {
        return new MemoryItem(UUID.randomUUID(), session, MemoryKind.TRANSCRIPT, text, Map.of(), createdAt);
    }

    private static UUID middleId(InMemoryContextStore store) {
        return store.recent("demo", Instant.EPOCH, 10).stream()
                .filter(item -> item.text().equals("middle"))
                .findFirst()
                .orElseThrow()
                .id();
    }
}
