(() => {
  const widget = document.querySelector("[data-nexora-chat]");
  if (!widget) return;

  const toggle = widget.querySelector("[data-chat-toggle]");
  const panel = widget.querySelector("#nexoraChatPanel");
  const close = widget.querySelector("[data-chat-close]");
  const messages = widget.querySelector("[data-chat-messages]");
  const form = widget.querySelector("[data-chat-form]");
  const input = widget.querySelector("#nexoraChatInput");
  const send = widget.querySelector("[data-chat-send]");
  const history = [];
  let busy = false;

  function setOpen(open) {
    panel.hidden = !open;
    toggle.setAttribute("aria-expanded", String(open));
    if (open) input.focus();
    else toggle.focus();
  }

  function addMessage(role, text, pending = false) {
    const bubble = document.createElement("div");
    bubble.className = `nexora-chat-message ${role}${pending ? " pending" : ""}`;
    const paragraph = document.createElement("p");
    paragraph.textContent = text;
    bubble.append(paragraph);
    messages.append(bubble);
    messages.scrollTop = messages.scrollHeight;
    return bubble;
  }

  function addHandoffLink(bubble) {
    const link = document.createElement("a");
    link.href = "https://wa.me/916303180265";
    link.target = "_blank";
    link.rel = "noopener";
    link.textContent = "Chat with our team on WhatsApp";
    bubble.append(link);
  }

  toggle.addEventListener("click", () => setOpen(panel.hidden));
  close.addEventListener("click", () => setOpen(false));
  panel.addEventListener("keydown", event => {
    if (event.key === "Escape") setOpen(false);
  });

  form.addEventListener("submit", async event => {
    event.preventDefault();
    const message = input.value.trim();
    if (busy || !message) return;

    const previousHistory = history.slice(-6);
    addMessage("user", message);
    input.value = "";
    busy = true;
    send.disabled = true;
    input.disabled = true;
    const pending = addMessage("assistant", "Preparing a reply...", true);

    try {
      const response = await fetch("/api/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message, history: previousHistory })
      });
      if (!response.ok) {
        if (response.status === 429) throw new Error("Please wait a moment before sending another message.");
        throw new Error("Chat is temporarily unavailable. Please contact our team directly.");
      }

      const result = await response.json();
      if (typeof result.reply !== "string" || !result.reply.trim()) {
        throw new Error("Chat is temporarily unavailable. Please contact our team directly.");
      }
      pending.remove();
      addMessage("assistant", result.reply);
      history.push({ role: "user", content: message }, { role: "assistant", content: result.reply });
      if (history.length > 6) history.splice(0, history.length - 6);
    } catch (error) {
      pending.remove();
      const failure = addMessage("assistant", error.message || "I couldn't send that just now.");
      addHandoffLink(failure);
      messages.scrollTop = messages.scrollHeight;
    } finally {
      busy = false;
      send.disabled = false;
      input.disabled = false;
      input.focus();
    }
  });
})();
