package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.hud.Hud;
import com.hrutishaa.iostack.ocr.OcrDocument;
import com.hrutishaa.iostack.ocr.OcrDraft;
import com.hrutishaa.iostack.ocr.OcrService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ocr")
public class OcrController {

    private static final Logger log = LoggerFactory.getLogger(OcrController.class);

    private final OcrService ocr;
    private final Hud hud;

    public OcrController(OcrService ocr, Hud hud) {
        this.ocr = ocr;
        this.hud = hud;
    }

    public record OcrRequest(String sessionId, String text, String label, String engine, Double confidence) {
    }

    public record OcrCaptureRequest(String sessionId, String label, String text) {
    }

    @PostMapping
    public ResponseEntity<OcrDocument> ingest(@RequestBody OcrRequest request) {
        OcrDocument document = ocr.ingest(new OcrDraft(
                request.sessionId(),
                request.text(),
                request.label(),
                request.engine(),
                request.confidence()));
        hud.reading(document);
        log.info("ingested ocr session={} chars={}", document.sessionId(), document.text().length());
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @PostMapping("/capture")
    public ResponseEntity<OcrDocument> capture(@RequestBody OcrCaptureRequest request) {
        OcrDocument document = ocr.capture(request.sessionId(), request.label(), request.text());
        hud.reading(document);
        log.info("captured ocr session={} chars={}", document.sessionId(), document.text().length());
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @GetMapping
    public ItemPage<OcrDocument> list(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) Integer limit
    ) {
        String session = SessionIds.normalize(sessionId);
        return new ItemPage<>(session, ocr.list(session, Requests.limit(limit)));
    }

    @GetMapping("/search")
    public ItemPage<OcrDocument> search(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Integer limit
    ) {
        String session = SessionIds.normalize(sessionId);
        List<OcrDocument> items = ocr.search(session, q, Requests.limit(limit));
        return new ItemPage<>(session, items);
    }
}
