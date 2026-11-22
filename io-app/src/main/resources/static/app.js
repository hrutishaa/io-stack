const $ = (id) => document.getElementById(id);

function sessionId() {
  const value = $("session").value.trim();
  return value || "demo";
}

function say(message, kind) {
  const el = $("status");
  el.textContent = message;
  el.dataset.kind = kind || "ok";
}

function esc(value) {
  return String(value ?? "").replace(/[&<>"']/g, (ch) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  }[ch]));
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      Accept: "application/json",
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...(options.headers || {}),
    },
  });
  if (response.status === 204) {
    return null;
  }
  const text = await response.text();
  const body = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error(body && body.message ? body.message : response.statusText);
  }
  return body;
}

function post(path, body) {
  return api(path, { method: "POST", body: JSON.stringify({ sessionId: sessionId(), ...body }) });
}

function items(list) {
  return (list && list.items) || [];
}

function renderFeed(id, rows, render) {
  $(id).innerHTML = rows.map(render).join("");
}

async function refresh() {
  const session = encodeURIComponent(sessionId());
  const [status, transcripts, notes, ocr, memory, display] = await Promise.all([
    api("/api/v1/hardware/status"),
    api(`/api/v1/transcripts?sessionId=${session}&limit=8`),
    api(`/api/v1/notes?sessionId=${session}&limit=8`),
    api(`/api/v1/ocr?sessionId=${session}&limit=8`),
    api(`/api/v1/context?sessionId=${session}&limit=12`),
    api("/api/v1/hardware/display"),
  ]);
  $("devices").innerHTML = status.devices
    .map((device) => `<span title="${esc(device.detail)}">${esc(device.role)} · ${esc(device.name)}</span>`)
    .join("");
  renderFeed("transcripts", items(transcripts), (row) => `
    <li><strong>${esc(row.speaker)}</strong> · ${esc(row.source)}
      <p>${esc(row.text)}</p></li>`);
  renderFeed("notes", items(notes), (row) => `
    <li><strong>${esc(row.title)}</strong>
      <p>${esc(row.body)}</p>
      <p class="meta">${esc((row.tags || []).join(" "))}</p></li>`);
  renderFeed("ocr", items(ocr), (row) => `
    <li><strong>${esc(row.label)}</strong> · ${esc(row.engine)}
      <p>${esc(row.text)}</p></li>`);
  renderFeed("memory", items(memory), (row) => `
    <li><span class="kind">${esc(row.kind)}</span>
      <p>${esc(row.text)}</p></li>`);
  showHud(display);
}

function showHud(display) {
  if (!display || !display.present) {
    $("hud-title").textContent = "No card";
    $("hud-body").textContent = "The waveguide stub is clear.";
    $("hud-footer").textContent = "";
    return;
  }
  $("hud-title").textContent = display.title || "Display";
  $("hud-body").textContent = display.body || "";
  $("hud-footer").textContent = (display.footer || []).join("  ·  ");
}

function showAnswer(answer) {
  $("answer").hidden = false;
  $("answer-text").textContent = answer.text;
  $("answer-meta").textContent = `${answer.engine} · examined ${answer.examined}`;
  $("citations").innerHTML = (answer.citations || [])
    .map((citation) => `<li>${esc(citation.kind)}: ${esc(citation.excerpt)}</li>`)
    .join("");
}

$("listen-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await post("/api/v1/hardware/mic/capture", {
      text: $("heard").value,
      speaker: $("speaker").value,
    });
    $("heard").value = "";
    say("Heard, stored, and shown on the display stub.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("ask-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    const answer = await post("/api/v1/qa", { question: $("question").value });
    showAnswer(answer);
    say("Answer is on the display stub.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("note-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    const tags = $("note-tags").value.split(/[,\s]+/).map((tag) => tag.trim()).filter(Boolean);
    await post("/api/v1/notes", {
      title: $("note-title").value,
      body: $("note-body").value,
      tags,
    });
    $("note-title").value = "";
    $("note-body").value = "";
    $("note-tags").value = "";
    say("Note captured.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("ocr-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    await post("/api/v1/ocr", { label: $("ocr-label").value, text: $("ocr-text").value });
    $("ocr-text").value = "";
    say("Screen text stored.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("ocr-capture").addEventListener("click", async () => {
  try {
    await post("/api/v1/ocr/capture", { label: $("ocr-label").value, text: $("ocr-text").value });
    $("ocr-text").value = "";
    say("Camera stub captured the frame text.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("search-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  try {
    const session = encodeURIComponent(sessionId());
    const q = encodeURIComponent($("ocr-query").value);
    const found = await api(`/api/v1/ocr/search?sessionId=${session}&q=${q}&limit=8`);
    renderFeed("ocr", items(found), (row) => `
      <li><strong>${esc(row.label)}</strong>
        <p>${esc(row.text)}</p></li>`);
    say(items(found).length ? `Found ${items(found).length} screen match(es).` : "No screen text matched.");
  } catch (error) {
    say(error.message, "err");
  }
});

$("refresh").addEventListener("click", () => refresh().then(() => say("Refreshed.")).catch((error) => say(error.message, "err")));

$("reset").addEventListener("click", async () => {
  try {
    await api(`/api/v1/sessions/${encodeURIComponent(sessionId())}`, { method: "DELETE" });
    $("answer").hidden = true;
    say("Session cleared.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("sample").addEventListener("click", async () => {
  try {
    await api(`/api/v1/sessions/${encodeURIComponent(sessionId())}`, { method: "DELETE" });
    await post("/api/v1/hardware/mic/capture", {
      text: "Design review moved to Thursday at 3pm in studio B.",
      speaker: "user",
    });
    await post("/api/v1/transcripts", {
      text: "Priya will bring the waveguide prototype.",
      speaker: "other",
      source: "microphone",
    });
    await post("/api/v1/notes", {
      title: "Before Thursday",
      body: "Send Priya the occlusion study before Thursday.",
      tags: ["follow-up"],
    });
    await post("/api/v1/ocr/capture", {
      label: "laptop",
      text: "Studio B — capacity 8 — display cart 2",
    });
    const answer = await post("/api/v1/qa", {
      question: "When is the design review and where is it?",
    });
    showAnswer(answer);
    say("Sample loop finished. The answer should name Thursday and studio B.");
    await refresh();
  } catch (error) {
    say(error.message, "err");
  }
});

$("session").addEventListener("change", () => refresh().catch((error) => say(error.message, "err")));

refresh().catch((error) => say(error.message, "err"));
