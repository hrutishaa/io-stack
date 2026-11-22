#!/usr/bin/env bash
# Walks the glasses loop against a running io-stack server.
set -euo pipefail

BASE="${IO_BASE_URL:-http://localhost:8080}"
SESSION="${IO_SESSION:-demo}"

post() {
  curl -fsS -X POST "$BASE$1" \
    -H 'Content-Type: application/json' \
    -d "$2"
  printf '\n'
}

curl -fsS -X DELETE "$BASE/api/v1/sessions/$SESSION" -o /dev/null

post /api/v1/hardware/mic/capture \
  "{\"sessionId\":\"$SESSION\",\"speaker\":\"user\",\"text\":\"Design review moved to Thursday at 3pm in studio B.\"}"

post /api/v1/transcripts \
  "{\"sessionId\":\"$SESSION\",\"speaker\":\"other\",\"source\":\"microphone\",\"text\":\"Priya will bring the waveguide prototype.\"}"

post /api/v1/notes \
  "{\"sessionId\":\"$SESSION\",\"title\":\"Before Thursday\",\"body\":\"Send Priya the occlusion study before Thursday.\",\"tags\":[\"follow-up\"]}"

post /api/v1/ocr/capture \
  "{\"sessionId\":\"$SESSION\",\"label\":\"laptop\",\"text\":\"Studio B — capacity 8 — display cart 2\"}"

answer=$(post /api/v1/qa \
  "{\"sessionId\":\"$SESSION\",\"question\":\"When is the design review and where is it?\"}")

printf '%s\n' "$answer"
printf '%s\n' "$answer" | grep -q 'Thursday'
printf '%s\n' "$answer" | grep -q 'studio B'
echo "demo ok"
