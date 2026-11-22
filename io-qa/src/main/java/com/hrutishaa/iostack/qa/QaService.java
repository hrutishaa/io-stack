package com.hrutishaa.iostack.qa;

import com.hrutishaa.iostack.context.ContextRanker;
import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.core.BadRequestException;
import com.hrutishaa.iostack.core.SessionIds;
import com.hrutishaa.iostack.core.TextChecks;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class QaService {

    private static final Duration MAX_WINDOW = Duration.ofDays(7);

    private final ContextStore context;
    private final AnswerEngine engine;
    private final ContextRanker ranker = new ContextRanker();
    private final Clock clock;

    public QaService(ContextStore context, AnswerEngine engine, Clock clock) {
        this.context = context;
        this.engine = engine;
        this.clock = clock;
    }

    public Answer ask(QaQuery query) {
        String sessionId = SessionIds.normalize(query.sessionId());
        String question = TextChecks.required("question", query.question());
        Duration window = query.window() == null ? Duration.ofHours(2) : query.window();
        if (window.isZero() || window.isNegative() || window.compareTo(MAX_WINDOW) > 0) {
            throw new BadRequestException("window must be between 1 minute and 7 days");
        }
        int maxItems = query.maxItems() <= 0 ? 200 : query.maxItems();
        int maxContext = query.maxContext() <= 0 ? 8 : query.maxContext();
        Instant since = clock.instant().minus(window);
        List<MemoryItem> recent = context.recent(sessionId, since, maxItems);
        List<MemoryItem> ranked = ranker.top(question, recent, maxContext);
        return engine.answer(question, ranked, recent.size());
    }
}
