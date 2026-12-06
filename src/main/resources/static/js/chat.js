const input = document.getElementById("messageInput");
const button = document.getElementById("sendButton");
const messages = document.getElementById("messages");
const statusNode = document.getElementById("status");
const conversationList = document.getElementById("conversationList");
let sending = false;

function conversationId() {
    return document.body.dataset.conversationId;
}

function addMessage(text, role) {
    const el = document.createElement("div");
    el.className = role + "-message";
    el.textContent = text;
    messages.appendChild(el);
    messages.scrollTop = messages.scrollHeight;
    return el;
}

async function sendMessage() {
    const text = input.value.trim();
    if (!text || sending) return;

    sending = true;
    button.disabled = true;
    input.value = "";
    addMessage(text, "user");
    const placeholder = addMessage("Агент обрабатывает запрос...", "assistant");
    statusNode.textContent = "Выполняется";

    try {
        const response = await fetch(`/api/conversations/${conversationId()}/messages`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ message: text })
        });
        if (!response.ok) {
            const body = await response.text();
            throw new Error(body || `HTTP ${response.status}`);
        }
        const result = await response.json();
        placeholder.textContent = result.answer || `Выполнение завершено: ${result.status}`;
        statusNode.textContent = result.status;
    } catch (error) {
        placeholder.textContent = "Ошибка: " + error.message;
        statusNode.textContent = "Ошибка";
    } finally {
        sending = false;
        button.disabled = false;
        input.focus();
    }
}

button.addEventListener("click", sendMessage);
input.addEventListener("keydown", event => {
    if (event.key === "Enter" && !event.shiftKey) {
        event.preventDefault();
        sendMessage();
    }
});

document.getElementById("newConversation").addEventListener("click", async () => {
    const response = await fetch("/api/conversations", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ title: "Новый диалог" })
    });
    if (!response.ok) return alert("Не удалось создать диалог");
    const result = await response.json();
    window.location.href = `/?conversationId=${result.conversationId}`;
});

document.addEventListener("DOMContentLoaded", async () => {
    const chatContainer = document.getElementById("chat-container");

    const conversationId =
        chatContainer.dataset.conversationId;

    try {
        const response = await fetch(
            `/api/conversations/${conversationId}/messages`
        );

        if (!response.ok) {
            throw new Error(
                `Не удалось загрузить историю: HTTP ${response.status}`
            );
        }

        const messages = await response.json();
        console.log(messages)
        renderMessages(messages);

    } catch (error) {
        console.error("Ошибка загрузки истории:", error);
    }
});

async function loadHistory() {
    try {
        const response = await fetch(`/api/conversations/${conversationId()}/messages`);
        if (!response.ok) return;
        const history = await response.json();
        if (!history.length) return;
        messages.replaceChildren();
        for (const message of history) {
            if (message.role === "user") {
                addMessage(message.content || "", "user");
            } else if (message.role === "assistant") {
                addMessage(message.content || "[вызов инструментов]", "assistant");
            } else if (message.role === "tool") {
                addMessage(`Инструмент ${message.name || "tool"}: ${message.content || ""}`, "assistant");
            }
        }
    } catch (error) {
        console.warn("Could not load conversation history", error);
    }
}

loadHistory();
