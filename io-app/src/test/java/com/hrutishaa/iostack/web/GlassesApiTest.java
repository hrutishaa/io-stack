package com.hrutishaa.iostack.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hrutishaa.iostack.qa.ExtractiveAnswerEngine;
import com.hrutishaa.iostack.qa.AnswerEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GlassesApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AnswerEngine answerEngine;

    @Test
    void demoPageIsServed() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    void defaultEngineIsOffline() {
        org.assertj.core.api.Assertions.assertThat(answerEngine).isInstanceOf(ExtractiveAnswerEngine.class);
    }

    @Test
    void sampleLoopAnswersFromRecentContextAndIsolatesSessions() throws Exception {
        mockMvc.perform(post("/api/v1/hardware/mic/capture")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"flow","text":"Design review moved to Thursday at 3pm in studio B.","speaker":"user"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("MICROPHONE"))
                .andExpect(jsonPath("$.speaker").value("USER"));

        mockMvc.perform(post("/api/v1/transcripts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"flow","text":"Priya will bring the waveguide prototype.","speaker":"other","source":"microphone"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"flow","title":"Before Thursday","body":"Send Priya the occlusion study before Thursday.","tags":["follow-up"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tags[0]").value("follow-up"));

        mockMvc.perform(post("/api/v1/ocr/capture")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"flow","label":"laptop","text":"Studio B — capacity 8 — display cart 2"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.engine").value("stub-ocr"));

        mockMvc.perform(post("/api/v1/transcripts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"other","text":"The wifi password is not in this session."}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/qa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"flow","question":"When is the design review and where is it?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.engine").value("extractive"))
                .andExpect(jsonPath("$.text", containsString("Thursday at 3pm")))
                .andExpect(jsonPath("$.text", containsString("studio B")))
                .andExpect(jsonPath("$.citations", hasSize(1)));

        mockMvc.perform(get("/api/v1/hardware/display"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.present").value(true))
                .andExpect(jsonPath("$.title").value("Answer"))
                .andExpect(jsonPath("$.body", containsString("Thursday")));

        mockMvc.perform(get("/api/v1/ocr/search").param("sessionId", "flow").param("q", "cart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));

        mockMvc.perform(get("/api/v1/context").param("sessionId", "flow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(4)));

        mockMvc.perform(get("/api/v1/notes").param("sessionId", "flow").param("tag", "follow-up"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Before Thursday"));
    }

    @Test
    void hardwareStatusNamesTheStubs() throws Exception {
        mockMvc.perform(get("/api/v1/hardware/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devices[*].name", hasItems(
                        "stub-microphone", "stub-camera", "in-memory-display", "stub-ocr", "passthrough-asr")));
    }

    @Test
    void rejectsBlankTranscriptBadSpeakerAndUnknownNote() throws Exception {
        mockMvc.perform(post("/api/v1/transcripts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("text is required"));

        mockMvc.perform(post("/api/v1/transcripts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"hello","speaker":"crowd"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("speaker")));

        mockMvc.perform(post("/api/v1/transcripts").content("not-json").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/notes/not-a-uuid"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/notes/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("note not found"));
    }

    @Test
    void deletedNoteLeavesMemoryAndResetClearsTheSession() throws Exception {
        String body = mockMvc.perform(post("/api/v1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"scratch","title":"Later","body":"Email the lab about the wifi password"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(body, "$.id");

        mockMvc.perform(post("/api/v1/qa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"scratch","question":"what about the wifi password?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text", containsString("wifi password")));

        mockMvc.perform(delete("/api/v1/notes/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/qa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"scratch","question":"what about the wifi password?"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Nothing in recent context answers that yet."));

        mockMvc.perform(post("/api/v1/ocr")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sessionId":"scratch","text":"Q3 revenue 4.2M","label":"slide"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/sessions/scratch"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/context").param("sessionId", "scratch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        mockMvc.perform(post("/api/v1/hardware/display/clear"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/hardware/display"))
                .andExpect(jsonPath("$.present").value(false));
    }
}
