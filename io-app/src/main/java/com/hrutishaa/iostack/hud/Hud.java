package com.hrutishaa.iostack.hud;

import com.hrutishaa.iostack.hardware.Display;
import com.hrutishaa.iostack.hardware.DisplayFrame;
import com.hrutishaa.iostack.notes.Note;
import com.hrutishaa.iostack.ocr.OcrDocument;
import com.hrutishaa.iostack.qa.Answer;
import com.hrutishaa.iostack.qa.Citation;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class Hud {

    private final Display display;
    private final Clock clock;

    public Hud(Display display, Clock clock) {
        this.display = display;
        this.clock = clock;
    }

    public void heard(String text) {
        display.show(new DisplayFrame("Heard", text, List.of("mic"), clock.instant()));
    }

    public void answer(Answer answer) {
        List<String> footer = answer.citations().stream()
                .map(citation -> citation.kind() + " · " + clip(citation.excerpt()))
                .toList();
        display.show(new DisplayFrame("Answer", answer.text(), footer, clock.instant()));
    }

    public void note(Note note) {
        String title = note.title() == null || note.title().isBlank() ? "Note" : note.title();
        display.show(new DisplayFrame(title, note.body(), note.tags(), clock.instant()));
    }

    public void reading(OcrDocument document) {
        display.show(new DisplayFrame(document.label(), document.text(), List.of(document.engine()), clock.instant()));
    }

    private static String clip(String text) {
        if (text.length() <= 80) {
            return text;
        }
        return text.substring(0, 79).trim() + "…";
    }
}
