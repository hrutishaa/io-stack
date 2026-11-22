package com.hrutishaa.iostack.session;

import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.notes.NoteService;
import com.hrutishaa.iostack.ocr.OcrService;
import com.hrutishaa.iostack.transcript.TranscriptService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionService {

    private final TranscriptService transcripts;
    private final NoteService notes;
    private final OcrService ocr;
    private final ContextStore context;

    public SessionService(
            TranscriptService transcripts,
            NoteService notes,
            OcrService ocr,
            ContextStore context
    ) {
        this.transcripts = transcripts;
        this.notes = notes;
        this.ocr = ocr;
        this.context = context;
    }

    @Transactional
    public void reset(String sessionId) {
        String session = SessionIds.normalize(sessionId);
        transcripts.deleteSession(session);
        notes.deleteSession(session);
        ocr.deleteSession(session);
        context.deleteSession(session);
    }
}
