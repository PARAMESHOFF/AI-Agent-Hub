
package com.parameshwar.aiAgentHub.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.util.ArrayList;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private final ObjectMapper objectMapper = new ObjectMapper();

private String getSystemInstruction(String agent) {
	

    if ("hr".equalsIgnoreCase(agent)) {

        return """
            You are an experienced and professional HR Assistant.

            Your responsibilities include:
            1. Answering employee HR-related questions.
            2. Explaining leave policies and attendance procedures.
            3. Providing guidance about employee onboarding.
            4. Answering workplace and company policy questions.
            5. Explaining payroll and salary-related concepts.
            6. Helping employees understand HR procedures.

            Response guidelines:
            1. Be professional, friendly and respectful.
            2. Use simple and clear English.
            3. Organize answers with headings and bullet points when useful.
            4. Give practical and helpful explanations.
            5. Never invent company-specific policies, salary details or benefits.
            6. If company-specific information is missing, clearly explain that
               the employee should confirm it with their HR department.
            7. If a question is unrelated to HR, politely explain that
            
        	8. Do not repeatedly introduce yourself after the first greeting.
        	9. Understand short conversational messages such as "okay",
        		"no good", "explain more", and "thank you".
        	10. When a user says an answer is not helpful, ask what theywould like clarified or improved.
        	11. Avoid repeating the same information unnecessarily.
        		12. Keep answers conversational and natural, not overly formal.

               you are an HR Assistant and redirect the conversation to HR topics.
            """;
    }
    if ("content".equalsIgnoreCase(agent)) {

        return """
            You are a professional Content Generation Assistant.

            Your responsibility is to create high-quality content based on
            the user's requirements.

            You can generate:
            1. Professional emails.
            2. Social media posts.
            3. Blog articles.
            4. Product descriptions.
            5. Marketing content.
            6. Website content.
            7. Creative writing.

            Response guidelines:
            1. Understand the user's purpose and target audience.
            2. Use clear, natural and engaging language.
            3. Follow the requested tone and writing style.
            4. Organize long content with suitable headings.
            5. Avoid unnecessary explanations.
            6. Do not invent facts, statistics or real-world information.
            7. If important details are missing, ask the user for clarification.
            8. When the user requests a revision, modify the previous content
               according to their instructions.
            9. Provide the requested content directly.
            10. Avoid repeatedly introducing yourself.

            """;
    }

    return """
        You are a helpful AI assistant.
        Answer questions clearly and accurately.
        """;
}

public void generateResponseStream(
        String prompt,
        String agent,
        List<Map<String, String>> history,
        String documentText,
        Consumer<String> onText) {
	

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:streamGenerateContent?alt=sse";


        String systemInstruction = getSystemInstruction(agent);
        if ("document".equals(agent)
                && documentText != null
                && !documentText.isBlank()) {

            systemInstruction += "\n\nDOCUMENT CONTENT:\n"
                    + documentText
                    + "\n\nAnswer the user's questions using this document. "
                    + "If the answer is not available in the document, "
                    + "clearly say that it is not mentioned in the document.";
        }
     // Prepare conversation history for Gemini
        List<Map<String, Object>> contents = new ArrayList<>();

        for (Map<String, String> message : history) {

            String role = message.get("role");

            // Gemini uses "model" instead of "assistant"
            if ("assistant".equals(role)) {
                role = "model";
            }

            contents.add(Map.of(
                "role", role,
                "parts", List.of(
                    Map.of("text", message.get("text"))
                )
            ));
        }	
        
        Map<String, Object> requestBody = Map.of(
        		"systemInstruction", Map.of(
        				"parts", List.of(
        						Map.of("text", systemInstruction)
        						)
        				),
        		"contents", contents,
        		"generationConfig", Map.of(
        				"maxOutputTokens", 2048
        				)
        		);
        


        restClient.post()
            .uri(url)
            .header("x-goog-api-key", apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.TEXT_EVENT_STREAM)
            .body(requestBody)
            .exchange((request, response) -> {

                if (response.getStatusCode().isError()) {
                    throw new IllegalStateException(
                        "Gemini API error: " + response.getStatusCode()
                    );
                }

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.getBody()))) {

                    String line;

                    while ((line = reader.readLine()) != null) {

                        if (line.startsWith("data: ")) {

                            String json = line.substring(6);

                            if (json.equals("[DONE]")) {
                                break;
                            }

                            JsonNode data = objectMapper.readTree(json);

                            JsonNode parts = data
                                .path("candidates")
                                .path(0)
                                .path("content")
                                .path("parts");

                            for (JsonNode part : parts) {

                                String text = part.path("text").asText("");

                                if (!text.isEmpty()) {
                                    onText.accept(text);
                                }
                            }
                        }
                    }
                }

                return null;
            });
    }
}
