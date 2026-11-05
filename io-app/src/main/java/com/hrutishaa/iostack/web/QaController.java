package com.hrutishaa.iostack.web;

import com.hrutishaa.iostack.config.IoProperties;
import com.hrutishaa.iostack.hud.Hud;
import com.hrutishaa.iostack.qa.Answer;
import com.hrutishaa.iostack.qa.QaQuery;
import com.hrutishaa.iostack.qa.QaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/qa")
public class QaController {

    private static final Logger log = LoggerFactory.getLogger(QaController.class);

    private final QaService qa;
    private final Hud hud;
    private final IoProperties properties;

    public QaController(QaService qa, Hud hud, IoProperties properties) {
        this.qa = qa;
        this.hud = hud;
        this.properties = properties;
    }

    public record QaRequest(String sessionId, String question, Integer windowMinutes) {
    }

    @PostMapping
    public Answer ask(@RequestBody QaRequest request) {
        Answer answer = qa.ask(new QaQuery(
                request.sessionId(),
                request.question(),
                Requests.window(request.windowMinutes(), properties.getQa().getWindowMinutes()),
                properties.getQa().getMaxItems(),
                properties.getQa().getMaxContext()));
        hud.answer(answer);
        log.info("answered question session={} engine={} examined={}",
                request.sessionId(), answer.engine(), answer.examined());
        return answer;
    }
}
