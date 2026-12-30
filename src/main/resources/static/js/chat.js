
// =====================================
// READ SELECTED AGENT
// =====================================

const urlParams = new URLSearchParams(window.location.search);
const agent = urlParams.get("agent");

const agentTitle = document.getElementById("agentTitle");

if (agent === "hr") {
    agentTitle.textContent = "HR Assistant";

} else if (agent === "document") {
    agentTitle.textContent = "Document Q&A Assistant";

    // Show document upload controls
    document.getElementById("documentUploadArea").style.display = "block";

} else if (agent === "content") {
    agentTitle.textContent = "Content Generator";

} else {
    agentTitle.textContent = "AI Assistant";
}


// =====================================
// GET HTML ELEMENTS
// =====================================

const chatForm = document.getElementById("chatForm");
const messageInput = document.getElementById("userMessage");
const chatBox = document.getElementById("chatBox");

const sendButton = chatForm.querySelector('button[type="submit"]');
const clearChatButton = document.getElementById("clearChatButton");


// =====================================
// DOCUMENT UPLOAD ELEMENTS
// =====================================

const uploadButton = document.getElementById("uploadButton");
const documentFile = document.getElementById("documentFile");
const selectedFileName = document.getElementById("selectedFileName");


// =====================================
// CONVERSATION HISTORY
// =====================================

const conversationHistory = [];


// =====================================
// UPLOADED DOCUMENT INFORMATION
// =====================================

let uploadedDocumentText = "";
let uploadedDocumentName = "";
let documentAttachedToChat = false;


// =====================================
// CSRF DETAILS
// =====================================

const csrfToken = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;


// =====================================
// PDF UPLOAD
// =====================================

// Open file selector
if (uploadButton && documentFile) {

    uploadButton.addEventListener("click", function() {
        documentFile.click();
    });

}


// Handle PDF selection and upload
if (documentFile) {

    documentFile.addEventListener("change", async function() {

        if (documentFile.files.length > 0) {

            const file = documentFile.files[0];

            selectedFileName.textContent = "Uploading...";

            const formData = new FormData();
            formData.append("file", file);

            try {

                const response = await fetch("/api/document/upload", {
                    method: "POST",
                    headers: {
                        [csrfHeader]: csrfToken
                    },
                    body: formData
                });

                if (!response.ok) {
                    throw new Error("Upload failed: " + response.status);
                }

                // Store extracted PDF text
                uploadedDocumentText = await response.text();

                // Store PDF filename
                uploadedDocumentName = file.name;

                // Mark document as ready
                documentAttachedToChat = true;

                selectedFileName.textContent =
                    file.name + " - Uploaded successfully";

                console.log("Extracted text:", uploadedDocumentText);

            } catch (error) {

                console.error("PDF upload error:", error);

                selectedFileName.textContent = "Upload failed";

                uploadedDocumentText = "";
                uploadedDocumentName = "";
                documentAttachedToChat = false;

            }

        }

    });

}


// =====================================
// CLEAR CHAT
// =====================================

if (clearChatButton) {

    clearChatButton.addEventListener("click", function() {

        // Clear all chat messages
        chatBox.innerHTML = "";

        // Clear conversation history
        conversationHistory.length = 0;

        // Clear uploaded PDF information
        uploadedDocumentText = "";
        uploadedDocumentName = "";
        documentAttachedToChat = false;

        // Reset PDF upload controls
        if (documentFile) {
            documentFile.value = "";
        }

        if (selectedFileName) {
            selectedFileName.textContent = "No document selected";
        }

        // Restore welcome message
        const welcomeMessage = document.createElement("p");

        welcomeMessage.classList.add("message");
        welcomeMessage.textContent = "Welcome! How can I help you today?";

        chatBox.appendChild(welcomeMessage);

        // Clear message input
        messageInput.value = "";

    });

}


// =====================================
// CHAT MESSAGE SUBMISSION
// =====================================

chatForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const message = messageInput.value.trim();

    if (message === "") return;

    // Disable send button while generating
    sendButton.disabled = true;
    sendButton.textContent = "Generating...";
    messageInput.disabled = true;


    // =====================================
    // DISPLAY USER MESSAGE
    // =====================================

    const userMessage = document.createElement("div");

    userMessage.classList.add("user-message");

    const messageText = document.createElement("p");

    messageText.textContent = "You: " + message;

    userMessage.appendChild(messageText);


    // Display PDF attachment if available
    if (documentAttachedToChat) {

        const attachment = document.createElement("p");

        attachment.textContent = "📄 " + uploadedDocumentName;

        attachment.classList.add("document-attachment");

        userMessage.appendChild(attachment);

        // Attachment displayed once
        documentAttachedToChat = false;

        // Clear file selection UI
        documentFile.value = "";
        selectedFileName.textContent = "No document selected";

    }


    chatBox.appendChild(userMessage);


    // =====================================
    // TYPING INDICATOR
    // =====================================

    const typingIndicator = document.createElement("div");

    typingIndicator.classList.add("typing-indicator");

    typingIndicator.textContent = "AI is typing...";

    chatBox.appendChild(typingIndicator);

    chatBox.scrollTop = chatBox.scrollHeight;


    // =====================================
    // STORE USER MESSAGE
    // =====================================

    conversationHistory.push({
        role: "user",
        text: message
    });

    messageInput.value = "";

    chatBox.scrollTop = chatBox.scrollHeight;


    try {

        // =====================================
        // SEND MESSAGE TO SPRING BOOT
        // =====================================

        const response = await fetch("/api/chat", {

            method: "POST",

            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken
            },

            body: JSON.stringify({

                message: message,
                agent: agent,
                history: conversationHistory,
                documentText: uploadedDocumentText

            })

        });


        if (!response.ok) {
            throw new Error("Server error: " + response.status);
        }


        // Remove typing indicator
        typingIndicator.remove();


        // =====================================
        // CREATE AI MESSAGE CONTAINER
        // =====================================

        const aiMessage = document.createElement("div");

        aiMessage.classList.add("ai-message");

        const heading = document.createElement("strong");

        heading.textContent = "AI:";

        const responseContent = document.createElement("div");

        aiMessage.appendChild(heading);
        aiMessage.appendChild(responseContent);

        chatBox.appendChild(aiMessage);


        // =====================================
        // READ AI RESPONSE STREAM
        // =====================================

        const reader = response.body.getReader();

        const decoder = new TextDecoder("utf-8");

        let fullResponse = "";


        while (true) {

            const { done, value } = await reader.read();

            if (done) break;

            const chunk = decoder.decode(value, { stream: true });

            // Divide text into words and spaces
            const words = chunk.split(/(\s+)/);


            for (const word of words) {

                if (word === "") continue;

                fullResponse += word;

                // Display formatted Markdown
                responseContent.innerHTML = marked.parse(fullResponse);

                // Scroll to latest text
                chatBox.scrollTop = chatBox.scrollHeight;

                // Typing delay
                await new Promise(resolve => setTimeout(resolve, 25));

            }

        }


        // Process remaining decoder data
        fullResponse += decoder.decode();


        // Final Markdown rendering
        responseContent.innerHTML = marked.parse(fullResponse);

        chatBox.scrollTop = chatBox.scrollHeight;

        console.log("Total response characters:", fullResponse.length);


        // =====================================
        // STORE AI RESPONSE
        // =====================================

        conversationHistory.push({
            role: "assistant",
            text: fullResponse
        });


    } catch (error) {

        console.error("Chat error:", error);

        const errorMessage = document.createElement("p");

        errorMessage.textContent = "AI: Sorry, something went wrong.";

        chatBox.appendChild(errorMessage);


    } finally {

        // Re-enable input after response
        typingIndicator.remove();

        sendButton.disabled = false;
        sendButton.textContent = "Send";

        messageInput.disabled = false;

        messageInput.focus();

    }

});



document.addEventListener("DOMContentLoaded", function () {

    const menuToggle = document.getElementById("menuToggle");
    const sidebar = document.querySelector(".sidebar");

    console.log("Menu button:", menuToggle);
    console.log("Sidebar:", sidebar);

    if (!menuToggle || !sidebar) {
        console.error("Menu button or sidebar not found!");
        return;
    }

    menuToggle.addEventListener("click", function () {

        console.log("Menu button clicked!");

        sidebar.classList.toggle("active");

        console.log("Sidebar classes:", sidebar.className);

    });

});
