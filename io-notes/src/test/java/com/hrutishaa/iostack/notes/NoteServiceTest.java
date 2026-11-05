package com.hrutishaa.iostack.notes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hrutishaa.iostack.context.InMemoryContextStore;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.NotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class NoteServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-05T16:00:00Z"), ZoneOffset.UTC);
    private final InMemoryContextStore context = new InMemoryContextStore();
    private final NoteService service = new NoteService(new InMemoryNoteStore(), context, clock);

    @Test
    void createDerivesATitleStoresTagsAndJoinsMemory() {
        Note note = service.create(new NoteDraft(
                "demo",
                "  ",
                "Send Priya the occlusion study before Thursday.",
                List.of("Follow-Up", "follow-up")));

        assertThat(note.title()).isEqualTo("Send Priya the occlusion study before Thursday.");
        assertThat(note.tags()).containsExactly("follow-up");
        assertThat(context.find(note.memoryId())).get().extracting(item -> item.kind()).isEqualTo(MemoryKind.NOTE);
        assertThat(service.search("demo", "priya", "follow-up", 10)).containsExactly(note);
        assertThat(service.search("demo", "priya", "other", 10)).isEmpty();
    }

    @Test
    void deleteRemovesTheNoteAndItsMemory() {
        Note note = service.create(new NoteDraft("demo", "Later", "Email the lab", List.of()));
        service.delete(note.id());
        assertThatThrownBy(() -> service.get(note.id())).isInstanceOf(NotFoundException.class);
        assertThat(context.find(note.memoryId())).isEmpty();
        assertThatThrownBy(() -> service.delete(note.id())).isInstanceOf(NotFoundException.class);
    }
}
