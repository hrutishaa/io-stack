# io-stack

Software stack for AI glasses in the spirit of a RayNeo iO-style device: listen, remember what was just heard, answer from that context, capture a note, and read text off a screen. This repository is the software MVP. It runs on a laptop. Glasses hardware is represented by interfaces and stubs, so the demos do not need a headset, microphone, or camera.

The default question engine is offline. It quotes sentences from recent session memory. An OpenAI-compatible model is optional and stays off unless you set environment variables. No API key is baked into the repo.

## What a session can do

1. Ingest a transcript, which is what a speech recognizer would emit from the microphone.
2. Keep that text in a session context memory, alongside notes and OCR text.
3. Answer a question from the recent window of that memory.
4. Capture a note, which joins the same memory.
5. Ingest OCR text, either already recognized or via the camera stub, and search it.
6. Show the latest HUD card on the display stub. The web demo renders that card.

## Architecture

```mermaid
flowchart LR
  Mic[Microphone port] --> ASR[Speech recognizer]
  ASR --> Transcript[Transcript ingest]
  Cam[Camera port] --> OCR[OCR engine]
  OCR --> Index[OCR index]
  Transcript --> Memory[Context memory]
  Notes[Note capture] --> Memory
  Index --> Memory
  Memory --> QA[Question answering]
  QA --> Display[Display port]
  Notes --> Display
  Index --> Display
```

Maven modules:

| Module | Role |
| --- | --- |
| `io-core` | Session ids, text limits, tags, shared errors |
| `io-hardware` | `Microphone`, `SpeechRecognizer`, `Camera`, `Display`, and laptop stubs |
| `io-context` | `ContextStore` plus the keyword ranker |
| `io-transcript` | Transcript ingest. Each line is also a memory item |
| `io-notes` | Note capture, search, and delete. Notes join memory |
| `io-ocr` | `OcrEngine`, ingest, camera capture, and search |
| `io-qa` | Question answering over a time window of memory |
| `io-app` | Spring Boot API, JPA adapters, web demo |
| `io-cli` | Command-line demo client |

`io-app` stores transcripts, notes, OCR documents, and memory rows. The default database is in-memory H2, created on startup and dropped when the process exits. Docker Compose can switch the same app to Postgres.

Retrieval is deliberately small. The ranker tokenizes the question, drops stopwords, and scores whole words, with a light prefix stem so "brings" still matches "bring". The extractive engine returns the best matching sentences and cites the memory rows they came from. It does not invent a time or a place that is not in those sentences. Search over OCR uses the same ranker and only looks at the newest 200 documents in the session.

## Hardware interfaces

These ports are the integration points for a real headset. The running demo binds the stubs in `AppConfig`.

### Microphone

`Microphone.capture` is where a driver would read PCM from the glasses mic array. `StubMicrophone` does not open an audio device. It accepts text that automatic speech recognition would already have produced. `PassthroughSpeechRecognizer` returns that text. A device build replaces the recognizer with an on-device or phone ASR call and can keep the transcript API unchanged.

`POST /api/v1/hardware/mic/capture` runs stub mic, then recognizer, then transcript ingest, then pushes a "Heard" card to the display.

### Camera

`Camera.grab` is where a driver would return a JPEG or YUV frame from the world-facing or screen-facing camera. `StubCamera` forwards `embeddedText` instead of pixels. `OcrEngine.recognize` is the model boundary. `StubOcrEngine` reads that embedded text, or UTF-8 bytes when the payload is mostly text, and rejects a binary buffer. A device build passes real frame bytes to an OCR runtime and posts the recognized string through the same ingest path.

`POST /api/v1/ocr` stores text that an on-glasses OCR chip already produced. `POST /api/v1/ocr/capture` goes through the camera stub and the OCR engine first.

### Display

`Display.show` takes a short HUD card: title, body, and a footer. `InMemoryDisplay` keeps the last card. `GET /api/v1/hardware/display` returns it, and the web demo draws it in the bottom bar. A waveguide or birdbath driver would map the same `DisplayFrame` onto the compositor. Brightness, focal plane, and dwell time belong in that driver, not in the memory or Q&A modules.

Answers, notes, heard lines, and OCR captures each update the card.

## Run

Requires Java 21 and Maven 3.9 or newer.

```bash
./mvnw -B verify
./mvnw -pl app -am spring-boot:run
```

Open <http://localhost:8080>. Use **Run sample** to clear the `demo` session, listen, note, read a screen, and ask when the design review is. The answer should include Thursday at 3pm and studio B.

CLI, against that server:

```bash
./mvnw -pl cli -am package -DskipTests
java -jar io-cli/target/io-cli-jar-with-dependencies.jar demo
java -jar io-cli/target/io-cli-jar-with-dependencies.jar listen --text "standup moved to 10"
java -jar io-cli/target/io-cli-jar-with-dependencies.jar ask "when is standup?"
```

Or without the assembled jar: `./mvnw -pl cli -am exec:java -Dexec.args="demo"`.

Curl script, same loop:

```bash
bash scripts/demo.sh
```

Health: `GET /actuator/health`.

### Docker Compose

Optional. This starts Postgres and the app with the `postgres` profile. Copy `.env.example` to `.env` if you want to override the local database password or turn on the language model. `.env` is gitignored.

```bash
docker compose up --build
```

The database password in the compose file is a local default for a demo port, not a credential for a shared environment.

## API

Base path `/api/v1`. Session ids match `[A-Za-z0-9._:-]{1,64}`. An empty session id becomes `default`.

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/transcripts` | Ingest recognized speech |
| `GET` | `/transcripts?sessionId&limit` | List transcripts |
| `POST` | `/hardware/mic/capture` | Stub mic, then ingest |
| `GET` | `/context?sessionId&since&limit` | Recent memory |
| `POST` | `/qa` | Ask over the recent window |
| `POST` | `/notes` | Capture a note |
| `GET` | `/notes?sessionId&q&tag&limit` | Search notes |
| `GET` | `/notes/{id}` | Fetch one note |
| `DELETE` | `/notes/{id}` | Delete the note and its memory |
| `POST` | `/ocr` | Store already-recognized text |
| `POST` | `/ocr/capture` | Camera stub, then OCR, then store |
| `GET` | `/ocr?sessionId&limit` | List screen text |
| `GET` | `/ocr/search?sessionId&q&limit` | Search screen text |
| `GET` | `/hardware/status` | Stub device names |
| `GET` | `/hardware/display` | Last HUD card |
| `POST` | `/hardware/display/clear` | Clear the HUD |
| `DELETE` | `/sessions/{sessionId}` | Drop one session |

Example:

```bash
curl -s -X POST localhost:8080/api/v1/transcripts \
  -H 'Content-Type: application/json' \
  -d '{"sessionId":"demo","text":"Design review moved to Thursday at 3pm in studio B.","speaker":"user"}'

curl -s -X POST localhost:8080/api/v1/qa \
  -H 'Content-Type: application/json' \
  -d '{"sessionId":"demo","question":"When is the design review and where is it?"}'
```

Errors are JSON: `{"error":"bad_request","message":"..."}`. Unknown notes return 404. A failed language-model call returns 502 and does not include the API key.

There is no authentication. This is a local demo. Do not expose the port to the public internet. A companion app in front of a real headset would authenticate the device.

## Configuration

| Variable | Default | Meaning |
| --- | --- | --- |
| `PORT` | `8080` | HTTP port |
| `IO_LLM_ENABLED` | `false` | Use the remote answer engine |
| `IO_LLM_BASE_URL` | `https://api.openai.com/v1` | OpenAI-compatible base URL |
| `IO_LLM_API_KEY` | empty | Bearer token. Required only when the model is enabled |
| `IO_LLM_MODEL` | `gpt-4o-mini` | Model name sent to that endpoint |
| `POSTGRES_HOST` | `localhost` | Used by the `postgres` profile |
| `POSTGRES_PORT` | `5432` | |
| `POSTGRES_DB` | `iostack` | |
| `POSTGRES_USER` | `iostack` | |
| `POSTGRES_PASSWORD` | `iostack` | Local compose default |

Question window defaults are `io.qa.window-minutes` (120), `io.qa.max-items` (200), and `io.qa.max-context` (8) in `application.yml`. A request can override the window with `windowMinutes` from 1 to 10080.

When `IO_LLM_ENABLED=true`, startup fails if `IO_LLM_API_KEY` is blank. The model is asked to answer only from the supplied snippets. Citations still point at the memory rows that were sent.

## Tests

`./mvnw -B verify` runs JUnit 5. A system Maven 3.9 or newer works the same way. Unit tests cover ranking, transcript rules, notes, the OCR stub, and extractive answers, including the design-review sample. `GlassesApiTest` drives the HTTP loop on H2. The CLI test runs `demo` against a local stub server. The language-model test uses a local HTTP server and checks that a failure does not echo the bearer token.

## Layout notes

Domain services are plain Java with Spring transactions on the write methods. JPA adapters in `io-app` implement the store ports. Replacing H2 with Postgres is a profile change, not a service change. Replacing a stub is a bean change in `AppConfig`: implement `Microphone`, `SpeechRecognizer`, `Camera`, `OcrEngine`, or `Display` and return that bean instead of the stub.
