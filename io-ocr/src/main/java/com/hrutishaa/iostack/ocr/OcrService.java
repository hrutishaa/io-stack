package com.hrutishaa.iostack.ocr;

import com.hrutishaa.iostack.context.ContextRanker;
import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.BadRequestException;
import com.hrutishaa.iostack.core.Confidence;
import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.core.TextChecks;
import com.hrutishaa.iostack.hardware.Camera;
import com.hrutishaa.iostack.hardware.CaptureRequest;
import com.hrutishaa.iostack.hardware.Frame;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OcrService {

    static final int SEARCH_WINDOW = 200;

    private static final Pattern LABEL = Pattern.compile("[A-Za-z0-9][A-Za-z0-9 .:_-]{0,119}");

    private final OcrIndex index;
    private final ContextStore context;
    private final Camera camera;
    private final OcrEngine engine;
    private final ContextRanker ranker = new ContextRanker();
    private final Clock clock;

    public OcrService(
            OcrIndex index,
            ContextStore context,
            Camera camera,
            OcrEngine engine,
            Clock clock
    ) {
        this.index = index;
        this.context = context;
        this.camera = camera;
        this.engine = engine;
        this.clock = clock;
    }

    @Transactional
    public OcrDocument ingest(OcrDraft draft) {
        String text = TextChecks.required("text", draft.text());
        double confidence = Confidence.check(draft.confidence(), 1.0);
        String engineName = TextChecks.optional("engine", draft.engine(), 64);
        if (engineName.isBlank()) {
            engineName = "external";
        }
        return save(draft.sessionId(), label(draft.label()), new OcrRecognition(text, confidence, engineName));
    }

    @Transactional
    public OcrDocument capture(String sessionId, String label, String embeddedText) {
        Frame frame = camera.grab(new CaptureRequest(label, embeddedText));
        OcrRecognition recognition = engine.recognize(frame);
        return save(sessionId, label(frame.label()), recognition);
    }

    public List<OcrDocument> list(String sessionId, int limit) {
        return index.list(SessionIds.normalize(sessionId), limit);
    }

    public List<OcrDocument> search(String sessionId, String query, int limit) {
        String session = SessionIds.normalize(sessionId);
        List<OcrDocument> documents = index.list(session, SEARCH_WINDOW);
        if (query == null || query.isBlank()) {
            return documents.stream().limit(Math.max(limit, 0)).toList();
        }
        record Hit(OcrDocument document, double score) {
        }
        List<Hit> hits = new ArrayList<>();
        for (OcrDocument document : documents) {
            double score = ranker.score(query, document.text() + " " + document.label());
            if (score > 0) {
                hits.add(new Hit(document, score));
            }
        }
        hits.sort(Comparator.comparingDouble(Hit::score).reversed()
                .thenComparing(hit -> hit.document().capturedAt(), Comparator.reverseOrder()));
        return hits.stream().limit(Math.max(limit, 0)).map(Hit::document).toList();
    }

    @Transactional
    public void deleteSession(String sessionId) {
        index.deleteSession(SessionIds.normalize(sessionId));
    }

    private OcrDocument save(String sessionId, String label, OcrRecognition recognition) {
        String session = SessionIds.normalize(sessionId);
        String text = TextChecks.required("text", recognition.text());
        UUID id = UUID.randomUUID();
        UUID memoryId = UUID.randomUUID();
        context.append(new MemoryItem(
                memoryId,
                session,
                MemoryKind.OCR,
                text,
                Map.of(
                        "ocrId", id.toString(),
                        "label", label,
                        "engine", recognition.engine()),
                clock.instant()));
        return index.save(new OcrDocument(
                id,
                session,
                text,
                label,
                recognition.engine(),
                recognition.confidence(),
                clock.instant(),
                memoryId));
    }

    private static String label(String raw) {
        String value = raw == null || raw.isBlank() ? "frame" : raw.trim();
        if (!LABEL.matcher(value).matches()) {
            throw new BadRequestException("label must match [A-Za-z0-9][A-Za-z0-9 .:_-]{0,119}");
        }
        return value;
    }
}
