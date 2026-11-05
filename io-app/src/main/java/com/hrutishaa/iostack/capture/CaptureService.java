package com.hrutishaa.iostack.capture;

import com.hrutishaa.iostack.hardware.AudioCapture;
import com.hrutishaa.iostack.hardware.ListenRequest;
import com.hrutishaa.iostack.hardware.Microphone;
import com.hrutishaa.iostack.hardware.Recognition;
import com.hrutishaa.iostack.hardware.SpeechRecognizer;
import com.hrutishaa.iostack.hud.Hud;
import com.hrutishaa.iostack.transcript.Speaker;
import com.hrutishaa.iostack.transcript.Transcript;
import com.hrutishaa.iostack.transcript.TranscriptDraft;
import com.hrutishaa.iostack.transcript.TranscriptService;
import com.hrutishaa.iostack.transcript.TranscriptSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CaptureService {

    private final Microphone microphone;
    private final SpeechRecognizer recognizer;
    private final TranscriptService transcripts;
    private final Hud hud;

    public CaptureService(
            Microphone microphone,
            SpeechRecognizer recognizer,
            TranscriptService transcripts,
            Hud hud
    ) {
        this.microphone = microphone;
        this.recognizer = recognizer;
        this.transcripts = transcripts;
        this.hud = hud;
    }

    @Transactional
    public Transcript listen(String sessionId, String text, Speaker speaker, Double confidence) {
        AudioCapture audio = microphone.capture(new ListenRequest(text, confidence));
        Recognition recognition = recognizer.recognize(audio);
        Transcript transcript = transcripts.ingest(new TranscriptDraft(
                sessionId,
                recognition.text(),
                speaker == null ? Speaker.USER : speaker,
                TranscriptSource.MICROPHONE,
                recognition.confidence(),
                null,
                null));
        hud.heard(transcript.text());
        return transcript;
    }
}
