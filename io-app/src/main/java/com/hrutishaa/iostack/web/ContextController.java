package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.context.ContextStore;
import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.core.BadRequestException;
import com.hrutishaa.iostack.core.SessionIds;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/context")
public class ContextController {

    private final ContextStore context;

    public ContextController(ContextStore context) {
        this.context = context;
    }

    @GetMapping
    public ItemPage<MemoryItem> recent(
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String since,
            @RequestParam(required = false) Integer limit
    ) {
        String session = SessionIds.normalize(sessionId);
        Instant from = Instant.EPOCH;
        if (since != null && !since.isBlank()) {
            try {
                from = Instant.parse(since.trim());
            } catch (DateTimeParseException ex) {
                throw new BadRequestException("since must be an ISO-8601 instant");
            }
        }
        return new ItemPage<>(session, context.recent(session, from, Requests.limit(limit)));
    }
}
