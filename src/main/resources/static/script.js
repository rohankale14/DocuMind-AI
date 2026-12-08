
(() => {
  "use strict";

  const STANDALONE =
    location.protocol === "file:" || ["5500", "5501", "5173", "3000"].includes(location.port);
  const API = (window.DOCUMIND_API_ORIGIN ?? (STANDALONE ? "http://localhost:8080" : "")) + "/api/documents";

  const MAX_FILE_MB = 10;
  const NOT_FOUND_TEXT = "the uploaded document does not contain this information";
  const PROCESSING_STEPS = [
    "Reading your document…",
    "Extracting text…",
    "Splitting it into chunks…",
    "Creating embeddings with Gemini…",
    "Saving to your library…",
  ];

  /* ---------- State ---------- */
  const state = {
    docs: [],
    activeId: null,
    chats: new Map(),
    pending: new Set(),
    uploading: false,
  };

  /* ---------- DOM helpers ---------- */
  const $ = (sel) => document.querySelector(sel);
  const NS = "http://www.w3.org/2000/svg";

  function ico(name, cls = "ico") {
    const svg = document.createElementNS(NS, "svg");
    svg.setAttribute("class", cls);
    svg.setAttribute("aria-hidden", "true");
    const use = document.createElementNS(NS, "use");
    use.setAttribute("href", "#i-" + name);
    svg.append(use);
    return svg;
  }


  function h(tag, props = {}, ...kids) {
    const el = document.createElement(tag);
    for (const [key, val] of Object.entries(props)) {
      if (val == null || val === false) continue;
      if (key === "class") el.className = val;
      else if (key.startsWith("on")) el.addEventListener(key.slice(2).toLowerCase(), val);
      else el.setAttribute(key, val === true ? "" : val);
    }
    for (const kid of kids.flat()) {
      if (kid == null || kid === false) continue;
      el.append(kid.nodeType ? kid : document.createTextNode(String(kid)));
    }
    return el;
  }

  const els = {
    app: $("#app"),
    scrim: $("#scrim"),
    menuBtn: $("#menuBtn"),
    newChatBtn: $("#newChatBtn"),
    docCount: $("#docCount"),
    docList: $("#docList"),
    libEmpty: $("#libEmpty"),
    healthDot: $("#healthDot"),
    healthText: $("#healthText"),
    fileInputBig: $("#fileInputBig"),
    bigDrop: $("#bigDrop"),
    topIcon: $("#topIcon"),
    docActions: $("#docActions"),
    themeBtn: $("#themeBtn"),
    composerWrap: $("#composerWrap"),
    docTitle: $("#docTitle"),
    docMeta: $("#docMeta"),
    processing: $("#processing"),
    processingFile: $("#processingFile"),
    processingStep: $("#processingStep"),
    welcomeEmpty: $("#welcomeEmpty"),
    welcomeReady: $("#welcomeReady"),
    thread: $("#thread"),
    messages: $("#messages"),
    composer: $("#composer"),
    input: $("#questionInput"),
    sendBtn: $("#sendBtn"),
    downloadBtn: $("#downloadBtn"),
    deleteBtn: $("#deleteBtn"),
    dropOverlay: $("#dropOverlay"),
    toasts: $("#toasts"),
    dialog: $("#confirmDialog"),
    confirmName: $("#confirmName"),
  };

  /* ---------- Small utilities ---------- */
  const fileType = (doc) => (doc.fileName || "").toLowerCase().endsWith(".pdf") ? "pdf" : "docx";
  const activeDoc = () => state.docs.find((d) => d.id === state.activeId) || null;

  function fmtDate(iso, withTime = false) {
    const d = new Date(iso);
    if (isNaN(d)) return "—";
    const opts = { day: "numeric", month: "short", year: "numeric" };
    if (withTime) Object.assign(opts, { hour: "2-digit", minute: "2-digit" });
    return d.toLocaleString(undefined, opts);
  }
  const fmtTime = (ms) => new Date(ms).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });

  function toast(message, type = "ok") {
    const t = h("div", { class: "toast " + type }, ico(type === "ok" ? "check" : "info"), h("span", {}, message));
    els.toasts.append(t);
    setTimeout(() => t.remove(), 4800);
  }

  /* ---------- API layer ---------- */
  async function request(path, options = {}) {
    let res;
    try {
      res = await fetch(API + path, options);
    } catch {
      throw new Error("Can't reach the DocuMind server. Is the Spring Boot app running?");
    }
    if (!res.ok) throw new Error(await errorMessage(res));
    return res;
  }

  async function errorMessage(res) {
    let body = "";
    try { body = (await res.text()).trim(); } catch { /* ignore */ }
    if (body) {
      try {
        const json = JSON.parse(body);
        if (json && typeof json.message === "string" && json.message) return json.message;
      } catch {
        if (body.length < 300) return body; // backend sends plain-text messages (e.g. "Only PDF and DOCX files are allowed")
      }
    }
    if (res.status === 404) return "Document not found.";
    if (res.status === 413) return "That file is larger than the server's upload limit.";
    return `The server returned an error (HTTP ${res.status}).`;
  }

  /* ---------- Rendering: library ---------- */
  function renderLibrary() {
    els.docCount.textContent = state.docs.length;
    els.docList.replaceChildren(
      ...state.docs.map((doc) => {
        const type = fileType(doc);
        return h(
          "li",
          { class: "doc-item" + (doc.id === state.activeId ? " active" : "") },
          h(
            "button",
            { class: "doc-open", type: "button", title: doc.fileName, onClick: () => selectDocument(doc.id) },
            h("span", { class: "file-badge " + type }, type.toUpperCase()),
            h("span", { class: "doc-text" }, h("strong", {}, doc.fileName), h("small", {}, fmtDate(doc.uploadedAt)))
          ),
          h(
            "button",
            { class: "icon-btn del", type: "button", "aria-label": "Delete " + doc.fileName, onClick: () => deleteDocument(doc.id) },
            ico("trash")
          )
        );
      })
    );
    els.libEmpty.hidden = state.docs.length > 0;
    els.docList.hidden = state.docs.length === 0;
  }

  /* ---------- Rendering: header ---------- */
  function renderDocDetails() {
    const doc = activeDoc();
    els.docActions.hidden = !doc; // Theme button stays visible on every page

    if (!doc) {
      els.topIcon.className = "doc-ico";
      els.topIcon.replaceChildren(ico("spark"));
      els.docTitle.textContent = "Dashboard";
      els.docMeta.textContent = "Upload a document to get started.";
      return;
    }

    const type = fileType(doc);
    els.topIcon.className = "doc-ico " + type;
    els.topIcon.replaceChildren(ico("doc"));
    els.docTitle.textContent = doc.fileName;
    els.docMeta.textContent = `${type === "pdf" ? "PDF" : "Word"} document · Uploaded ${fmtDate(doc.uploadedAt, true)}`;
  }

  /* ---------- Rendering: messages ---------- */
  function avatar() { return h("div", { class: "avatar" }, "AI"); }


  function inline(text) {
    const out = [];
    const re = /(\*\*[^*]+\*\*|`[^`]+`)/g;
    let last = 0, m;
    while ((m = re.exec(text))) {
      if (m.index > last) out.push(text.slice(last, m.index));
      const tok = m[0];
      out.push(tok.startsWith("**") ? h("strong", {}, tok.slice(2, -2)) : h("code", {}, tok.slice(1, -1)));
      last = m.index + tok.length;
    }
    if (last < text.length) out.push(text.slice(last));
    return out;
  }

  function renderRich(container, text) {
    let list = null;
    for (const line of text.split(/\r?\n/)) {
      const bullet = line.match(/^\s*[*\-•]\s+(.*)$/);
      const number = line.match(/^\s*\d+[.)]\s+(.*)$/);
      if (bullet || number) {
        const tag = bullet ? "UL" : "OL";
        if (!list || list.tagName !== tag) {
          list = h(tag.toLowerCase());
          container.append(list);
        }
        list.append(h("li", {}, ...inline((bullet || number)[1])));
        continue;
      }
      list = null;
      if (line.trim()) container.append(h("p", {}, ...inline(line)));
    }
  }

  function copyText(text) {
    const done = () => toast("Answer copied");
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(text).then(done, () => toast("Couldn't copy", "err"));
    } else {
      const ta = h("textarea", { style: "position:fixed;opacity:0" });
      ta.value = text;
      document.body.append(ta);
      ta.select();
      try { document.execCommand("copy"); done(); } catch { toast("Couldn't copy", "err"); }
      ta.remove();
    }
  }

  function messageRow(m, docId) {
    if (m.role === "user") {
      return h("div", { class: "row user" }, h("div", { class: "bubble user" }, m.text));
    }

    const body = h("div", { class: "prose" });
    renderRich(body, m.text);

    const foot = h("div", { class: "bubble-foot" }, h("time", {}, fmtTime(m.at)));
    if (m.kind === "error") {
      foot.append(h("button", { class: "mini-btn", type: "button", onClick: () => retry(docId, m) }, ico("refresh"), "Try again"));
    } else {
      foot.append(h("button", { class: "mini-btn", type: "button", onClick: () => copyText(m.text) }, ico("copy"), "Copy"));
    }

    const cls = "bubble ai" + (m.kind === "notfound" ? " notice" : "") + (m.kind === "error" ? " error" : "");
    const tag =
      m.kind === "notfound" ? h("div", { class: "tag-line" }, ico("info"), "Not found in this document")
      : m.kind === "error" ? h("div", { class: "tag-line" }, ico("info"), "Couldn't get an answer")
      : null;

    return h("div", { class: "row ai" }, avatar(), h("div", { class: cls }, tag, body, foot));
  }

  function typingRow() {
    return h("div", { class: "row ai" }, avatar(), h("div", { class: "bubble ai typing", "aria-label": "DocuMind is thinking" }, h("span"), h("span"), h("span")));
  }

  function renderMessages() {
    const doc = activeDoc();
    const msgs = doc ? state.chats.get(doc.id) || [] : [];
    const waiting = doc && state.pending.has(doc.id);

    els.welcomeEmpty.hidden = !!doc;
    els.welcomeReady.hidden = !doc || msgs.length > 0 || waiting;
    els.thread.hidden = !doc || (msgs.length === 0 && !waiting);

    els.thread.replaceChildren(...msgs.map((m) => messageRow(m, doc.id)), ...(waiting ? [typingRow()] : []));
    // Chat follows the newest message; welcome screens stay at the top.
    els.messages.scrollTop = els.thread.hidden ? 0 : els.messages.scrollHeight;
  }

  function renderComposer() {
    const doc = activeDoc();
    const busy = doc && state.pending.has(doc.id);
    els.composerWrap.hidden = !doc;
    els.input.disabled = !doc || busy;
    els.sendBtn.disabled = !doc || busy || !els.input.value.trim();
    els.input.placeholder = busy ? "DocuMind is finding the answer…" : "Ask anything about your document…";
  }

  function renderAll() {
    renderLibrary();
    renderDocDetails();
    renderMessages();
    renderComposer();
  }

  /* ---------- Actions: documents ---------- */
  async function loadDocuments() {
    const res = await request("");
    const docs = await res.json();
    docs.sort((a, b) => b.id - a.id); // newest first
    state.docs = docs;
    if (!docs.some((d) => d.id === state.activeId)) state.activeId = null;
  }

  function selectDocument(id) {
    state.activeId = id;
    try { localStorage.setItem("documind.active", String(id)); } catch { /* storage blocked */ }
    if (!state.chats.has(id)) state.chats.set(id, []);
    renderAll();
    els.app.classList.remove("nav-open");
    if (!els.input.disabled) els.input.focus();
  }

  async function uploadFile(file) {
    if (!file || state.uploading) return;

    const name = file.name.toLowerCase();
    if (!name.endsWith(".pdf") && !name.endsWith(".docx")) return toast("Only PDF and DOCX files are supported.", "err");
    if (file.size === 0) return toast("That file is empty.", "err");
    if (file.size > MAX_FILE_MB * 1024 * 1024) return toast(`Please choose a file under ${MAX_FILE_MB} MB.`, "err");

    state.uploading = true;
    els.processing.hidden = false;
    els.processingFile.textContent = file.name;
    let step = 0;
    els.processingStep.textContent = PROCESSING_STEPS[0];
    const timer = setInterval(() => {
      step = Math.min(step + 1, PROCESSING_STEPS.length - 1);
      els.processingStep.textContent = PROCESSING_STEPS[step];
    }, 2200);

    try {
      const form = new FormData();
      form.append("file", file);
      const res = await request("/upload", { method: "POST", body: form });
      const message = await res.text(); // "Document uploaded successfully. ID: 12"
      const newId = Number((message.match(/ID:\s*(\d+)/) || [])[1]);
      await loadDocuments();
      renderLibrary();
      if (newId && state.docs.some((d) => d.id === newId)) selectDocument(newId);
      else renderAll();
      toast("Document ready — ask your first question!");
    } catch (err) {
      toast(err.message, "err");
    } finally {
      clearInterval(timer);
      state.uploading = false;
      els.processing.hidden = true;
      els.fileInputBig.value = "";
    }
  }

  function confirmDelete(doc) {
    return new Promise((resolve) => {
      els.confirmName.textContent = doc.fileName;
      els.dialog.returnValue = "";
      els.dialog.addEventListener("close", () => resolve(els.dialog.returnValue === "confirm"), { once: true });
      els.dialog.showModal();
    });
  }

  async function deleteDocument(id) {
    const doc = state.docs.find((d) => d.id === id);
    if (!doc || !(await confirmDelete(doc))) return;
    try {
      await request("/" + id, { method: "DELETE" });
      state.chats.delete(id);
      state.pending.delete(id);
      await loadDocuments();
      if (state.activeId === id) state.activeId = state.docs[0]?.id ?? null;
      renderAll();
      toast("Document deleted");
    } catch (err) {
      toast(err.message, "err");
    }
  }

  function downloadDocument() {
    const doc = activeDoc();
    if (!doc) return;
    const a = h("a", { href: `${API}/${doc.id}/download`, download: doc.fileName });
    document.body.append(a);
    a.click();
    a.remove();
  }

  /* ---------- Actions: chat ---------- */
  function pushMessage(id, msg) {
    if (!state.chats.has(id)) return; // document was deleted meanwhile
    state.chats.get(id).push({ at: Date.now(), ...msg });
  }

  async function fetchAnswer(id, question) {
    state.pending.add(id);
    renderMessages();
    renderComposer();
    try {
      const res = await request(`/${id}/ask`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ question }),
      });
      const text = (await res.text()).trim() || "No answer was returned.";
      const notFound = text.toLowerCase().replace(/[."]/g, "").includes(NOT_FOUND_TEXT);
      pushMessage(id, { role: "ai", text, kind: notFound ? "notfound" : "normal" });
    } catch (err) {
      pushMessage(id, { role: "ai", text: err.message, kind: "error", question });
    } finally {
      state.pending.delete(id);
      if (state.activeId === id) {
        renderMessages();
        renderComposer();
        if (!els.input.disabled) els.input.focus();
      }
    }
  }

  function ask(question) {
    const q = question.trim();
    const id = state.activeId;
    if (!q || !id || state.pending.has(id)) return;
    pushMessage(id, { role: "user", text: q });
    els.input.value = "";
    autoGrow();
    fetchAnswer(id, q);
  }

  function retry(id, errorMsg) {
    const list = state.chats.get(id);
    if (!list || state.pending.has(id)) return;
    list.splice(list.indexOf(errorMsg), 1);
    fetchAnswer(id, errorMsg.question);
  }

  // "New conversation" returns to the dashboard (upload card in the middle, library stays on the left).
  function newConversation() {
    state.activeId = null;
    try { localStorage.removeItem("documind.active"); } catch { /* ignore */ }
    renderAll();
    els.app.classList.remove("nav-open");
  }

  /* ---------- Theme (light / dark) ---------- */
  function applyTheme(theme) {
    document.documentElement.dataset.theme = theme;
    const dark = theme === "dark";
    els.themeBtn.setAttribute("aria-pressed", String(dark));
    els.themeBtn.title = dark ? "Switch to light theme" : "Switch to dark theme";
  }

  function toggleTheme() {
    const next = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
    applyTheme(next);
    try { localStorage.setItem("documind.theme", next); } catch { /* storage blocked */ }
  }

  /* ---------- Health check ---------- */
  async function checkHealth() {
    try {
      const res = await fetch(API + "/health", { cache: "no-store" });
      if (!res.ok) throw new Error();
      els.healthDot.className = "dot on";
      els.healthText.textContent = "Server online";
    } catch {
      els.healthDot.className = "dot off";
      els.healthText.textContent = "Server offline";
    }
  }

  /* ---------- Composer behaviour ---------- */
  function autoGrow() {
    const MAX = 150; // keep in sync with max-height in style.css
    els.input.style.height = "auto";
    els.input.style.height = Math.min(els.input.scrollHeight, MAX) + "px";
    els.input.style.overflowY = els.input.scrollHeight > MAX ? "auto" : "hidden";
    renderComposer();
  }

  /* ---------- Events ---------- */
  els.composer.addEventListener("submit", (e) => { e.preventDefault(); ask(els.input.value); });
  els.input.addEventListener("input", autoGrow);
  els.input.addEventListener("keydown", (e) => {
    if (e.key === "Enter" && !e.shiftKey && !e.isComposing) {
      e.preventDefault();
      ask(els.input.value);
    }
  });

  els.fileInputBig.addEventListener("change", () => uploadFile(els.fileInputBig.files[0]));
  els.bigDrop.addEventListener("keydown", (e) => {
    if (e.key === "Enter" || e.key === " ") { e.preventDefault(); els.fileInputBig.click(); }
  });

  els.newChatBtn.addEventListener("click", newConversation);
  els.themeBtn.addEventListener("click", toggleTheme);
  els.downloadBtn.addEventListener("click", downloadDocument);
  els.deleteBtn.addEventListener("click", () => state.activeId && deleteDocument(state.activeId));
  els.menuBtn.addEventListener("click", () => els.app.classList.add("nav-open"));
  els.scrim.addEventListener("click", () => els.app.classList.remove("nav-open"));

  // Drag a file anywhere on the page to upload it.
  let dragDepth = 0;
  const hasFiles = (e) => e.dataTransfer && [...e.dataTransfer.types].includes("Files");
  window.addEventListener("dragenter", (e) => { if (hasFiles(e)) { dragDepth++; els.dropOverlay.classList.add("show"); } });
  window.addEventListener("dragleave", (e) => { if (hasFiles(e) && --dragDepth <= 0) { dragDepth = 0; els.dropOverlay.classList.remove("show"); } });
  window.addEventListener("dragover", (e) => { if (hasFiles(e)) e.preventDefault(); });
  window.addEventListener("drop", (e) => {
    if (!hasFiles(e)) return;
    e.preventDefault();
    dragDepth = 0;
    els.dropOverlay.classList.remove("show");
    uploadFile(e.dataTransfer.files[0]);
  });

  /* ---------- Start ---------- */
  async function init() {
    applyTheme(document.documentElement.dataset.theme === "dark" ? "dark" : "light");
    renderAll();
    checkHealth();
    setInterval(checkHealth, 30000);
    try {
      await loadDocuments();
      let saved = null;
      try { saved = Number(localStorage.getItem("documind.active")); } catch { /* ignore */ }
      const first = state.docs.find((d) => d.id === saved) || state.docs[0];
      if (first) selectDocument(first.id);
      else renderAll();
    } catch (err) {
      renderAll();
      toast(err.message, "err");
    }
  }
  init();
})();