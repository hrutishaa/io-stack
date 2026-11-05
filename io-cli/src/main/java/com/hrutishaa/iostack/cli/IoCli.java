package com.hrutishaa.iostack.cli;

import java.io.PrintStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;

public final class IoCli {

    private final Api api;
    private final PrintStream out;
    private final PrintStream err;

    public IoCli(Api api, PrintStream out, PrintStream err) {
        this.api = api;
        this.out = out;
        this.err = err;
    }

    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        System.exit(code);
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        Parsed parsed = Parsed.parse(args);
        if (parsed.help || parsed.command.equals("help")) {
            out.print(HELP);
            return 0;
        }
        Api api = new HttpApi(URI.create(parsed.baseUrl));
        return new IoCli(api, out, err).execute(parsed);
    }

    int execute(Parsed parsed) {
        try {
            return switch (parsed.command) {
                case "status" -> status(parsed);
                case "listen" -> listen(parsed);
                case "ask" -> ask(parsed);
                case "note" -> note(parsed);
                case "ocr" -> ocr(parsed);
                case "search" -> search(parsed);
                case "context" -> context(parsed);
                case "transcripts" -> transcripts(parsed);
                case "notes" -> notes(parsed);
                case "display" -> display(parsed);
                case "demo" -> demo(parsed);
                default -> {
                    err.println("Unknown command: " + parsed.command);
                    err.print(HELP);
                    yield 1;
                }
            };
        } catch (ApiException ex) {
            err.println(ex.getMessage());
            return 2;
        } catch (IllegalArgumentException ex) {
            err.println(ex.getMessage());
            return 1;
        }
    }

    private int status(Parsed parsed) {
        return print(parsed, api.get("/api/v1/hardware/status"), "devices");
    }

    private int listen(Parsed parsed) {
        Map<String, Object> body = sessionBody(parsed);
        body.put("text", required(parsed, "text", "listen requires --text"));
        if (parsed.option("speaker") != null) {
            body.put("speaker", parsed.option("speaker"));
        }
        if (parsed.option("confidence") != null) {
            body.put("confidence", Double.valueOf(parsed.option("confidence")));
        }
        JsonNode saved = api.post("/api/v1/hardware/mic/capture", body);
        if (parsed.json) {
            out.println(saved.toString());
        } else {
            out.println("heard " + saved.path("id").asString());
            out.println(saved.path("text").asString());
        }
        return 0;
    }

    private int ask(Parsed parsed) {
        Map<String, Object> body = sessionBody(parsed);
        body.put("question", required(parsed, "text", "ask requires a question"));
        if (parsed.option("window-minutes") != null) {
            body.put("windowMinutes", Integer.valueOf(parsed.option("window-minutes")));
        }
        JsonNode answer = api.post("/api/v1/qa", body);
        if (parsed.json) {
            out.println(answer.toString());
        } else {
            out.println(answer.path("text").asString());
            out.println("(" + answer.path("engine").asString() + ", examined " + shown(answer.path("examined")) + ")");
        }
        return 0;
    }

    private int note(Parsed parsed) {
        Map<String, Object> body = sessionBody(parsed);
        body.put("body", required(parsed, "body", "note requires --body"));
        if (parsed.option("title") != null) {
            body.put("title", parsed.option("title"));
        }
        if (!parsed.tags.isEmpty()) {
            body.put("tags", parsed.tags);
        }
        JsonNode saved = api.post("/api/v1/notes", body);
        if (parsed.json) {
            out.println(saved.toString());
        } else {
            out.println("note " + saved.path("id").asString());
            out.println(saved.path("title").asString());
        }
        return 0;
    }

    private int ocr(Parsed parsed) {
        Map<String, Object> body = sessionBody(parsed);
        body.put("text", required(parsed, "text", "ocr requires --text"));
        if (parsed.option("label") != null) {
            body.put("label", parsed.option("label"));
        }
        JsonNode saved = api.post("/api/v1/ocr/capture", body);
        if (parsed.json) {
            out.println(saved.toString());
        } else {
            out.println("ocr " + saved.path("id").asString() + " via " + saved.path("engine").asString());
            out.println(saved.path("text").asString());
        }
        return 0;
    }

    private int search(Parsed parsed) {
        String query = required(parsed, "text", "search requires a query");
        JsonNode found = api.get("/api/v1/ocr/search?sessionId=" + parsed.session + "&q=" + encode(query) + "&limit=10");
        return printItems(parsed, found);
    }

    private int context(Parsed parsed) {
        return printItems(parsed, api.get("/api/v1/context?sessionId=" + parsed.session + "&limit=20"));
    }

    private int transcripts(Parsed parsed) {
        return printItems(parsed, api.get("/api/v1/transcripts?sessionId=" + parsed.session + "&limit=20"));
    }

    private int notes(Parsed parsed) {
        return printItems(parsed, api.get("/api/v1/notes?sessionId=" + parsed.session + "&limit=20"));
    }

    private int display(Parsed parsed) {
        JsonNode frame = api.get("/api/v1/hardware/display");
        if (parsed.json) {
            out.println(frame.toString());
            return 0;
        }
        if (!frame.path("present").asBoolean(false)) {
            out.println("display clear");
            return 0;
        }
        out.println(frame.path("title").asString());
        out.println(frame.path("body").asString());
        return 0;
    }

    private int demo(Parsed parsed) {
        api.delete("/api/v1/sessions/" + parsed.session);
        listenText(parsed, "Design review moved to Thursday at 3pm in studio B.");
        Map<String, Object> other = sessionBody(parsed);
        other.put("text", "Priya will bring the waveguide prototype.");
        other.put("speaker", "other");
        other.put("source", "microphone");
        api.post("/api/v1/transcripts", other);
        out.println("heard Priya will bring the waveguide prototype.");
        Map<String, Object> note = sessionBody(parsed);
        note.put("title", "Before Thursday");
        note.put("body", "Send Priya the occlusion study before Thursday.");
        note.put("tags", List.of("follow-up"));
        api.post("/api/v1/notes", note);
        out.println("noted Send Priya the occlusion study before Thursday.");
        Map<String, Object> ocr = sessionBody(parsed);
        ocr.put("label", "laptop");
        ocr.put("text", "Studio B — capacity 8 — display cart 2");
        api.post("/api/v1/ocr/capture", ocr);
        out.println("read Studio B — capacity 8 — display cart 2");
        Map<String, Object> question = sessionBody(parsed);
        question.put("question", "When is the design review and where is it?");
        JsonNode answer = api.post("/api/v1/qa", question);
        String text = answer.path("text").asString();
        out.println("answer " + text);
        if (!text.contains("Thursday") || !text.contains("studio B")) {
            err.println("demo answer did not use the design-review sentence");
            return 2;
        }
        return 0;
    }

    private void listenText(Parsed parsed, String text) {
        Map<String, Object> body = sessionBody(parsed);
        body.put("text", text);
        body.put("speaker", "user");
        api.post("/api/v1/hardware/mic/capture", body);
        out.println("heard " + text);
    }

    private int print(Parsed parsed, JsonNode node, String ignored) {
        out.println(parsed.json ? node.toString() : node.toPrettyString());
        return 0;
    }

    private int printItems(Parsed parsed, JsonNode page) {
        if (parsed.json) {
            out.println(page.toString());
            return 0;
        }
        JsonNode list = page.path("items");
        if (!list.isArray() || list.isEmpty()) {
            out.println("(empty)");
            return 0;
        }
        for (JsonNode item : list) {
            String kind = item.path("kind").asString("");
            String title = item.path("title").asString(item.path("label").asString(""));
            String text = item.path("text").asString(item.path("body").asString(""));
            out.println((kind.isBlank() ? "" : kind + " ") + (title.isBlank() ? "" : title + " — ") + text);
        }
        return 0;
    }

    private static Map<String, Object> sessionBody(Parsed parsed) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("sessionId", parsed.session);
        return body;
    }

    private static String required(Parsed parsed, String option, String message) {
        String value = parsed.option(option);
        if (value == null || value.isBlank()) {
            value = parsed.tail.isBlank() ? null : parsed.tail;
        }
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static String shown(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return "";
        }
        return node.isString() ? node.asString() : node.toString();
    }

    private static String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }

    static final String HELP = """
            io-cli — demo client for the io-stack glasses API

            Usage:
              io-cli [--base-url URL] [--session ID] [--json] <command> [options]

            Commands:
              status
              listen --text TEXT [--speaker user|other|unknown]
              ask QUESTION
              note --body TEXT [--title TEXT] [--tag TAG]
              ocr --text TEXT [--label NAME]
              search QUERY
              context
              transcripts
              notes
              display
              demo
              help

            The server must already be running. Default URL is http://localhost:8080
            and the default session is demo. `demo` resets that session, then listens,
            notes, reads a screen, and asks when the design review is.
            """;

    interface Api {
        JsonNode get(String path);

        JsonNode post(String path, Map<String, Object> body);

        void delete(String path);
    }

    static final class Parsed {
        final String command;
        final String baseUrl;
        final String session;
        final boolean json;
        final boolean help;
        final String tail;
        final List<String> tags;
        private final Map<String, String> options;

        Parsed(
                String command,
                String baseUrl,
                String session,
                boolean json,
                boolean help,
                String tail,
                List<String> tags,
                Map<String, String> options
        ) {
            this.command = command;
            this.baseUrl = baseUrl;
            this.session = session;
            this.json = json;
            this.help = help;
            this.tail = tail;
            this.tags = tags;
            this.options = options;
        }

        String option(String name) {
            return options.get(name);
        }

        static Parsed parse(String[] args) {
            Map<String, String> options = new LinkedHashMap<>();
            List<String> positionals = new ArrayList<>();
            List<String> tags = new ArrayList<>();
            boolean json = false;
            boolean help = false;
            for (int i = 0; i < args.length; i++) {
                String token = args[i];
                if ("--json".equals(token)) {
                    json = true;
                } else if ("--help".equals(token) || "-h".equals(token)) {
                    help = true;
                } else if ("--tag".equals(token)) {
                    tags.add(next(args, ++i, token));
                } else if (token.startsWith("--")) {
                    options.put(token.substring(2), next(args, ++i, token));
                } else {
                    positionals.add(token);
                }
            }
            String command = positionals.isEmpty() ? "help" : positionals.get(0);
            String tail = positionals.size() <= 1 ? "" : String.join(" ", positionals.subList(1, positionals.size()));
            return new Parsed(
                    command,
                    options.getOrDefault("base-url", "http://localhost:8080"),
                    options.getOrDefault("session", "demo"),
                    json,
                    help,
                    tail,
                    tags,
                    options);
        }

        private static String next(String[] args, int index, String flag) {
            if (index >= args.length) {
                throw new IllegalArgumentException(flag + " requires a value");
            }
            return args[index];
        }
    }
}
