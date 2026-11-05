package com.hrutishaa.iostack.transcript;

import java.util.List;

public interface TranscriptLog {

    Transcript append(Transcript transcript);

    List<Transcript> list(String sessionId, int limit);

    void deleteSession(String sessionId);
}
