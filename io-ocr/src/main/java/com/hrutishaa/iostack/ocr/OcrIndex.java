package com.hrutishaa.iostack.ocr;

import java.util.List;

public interface OcrIndex {

    OcrDocument save(OcrDocument document);

    List<OcrDocument> list(String sessionId, int limit);

    void deleteSession(String sessionId);
}
