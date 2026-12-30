
package com.parameshwar.aiAgentHub.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import java.util.List;

import com.parameshwar.aiAgentHub.service.GeminiService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final GeminiService geminiService;

    public ChatController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public StreamingResponseBody chat(
            @RequestBody Map<String, Object> request) {

        String prompt =(String) request.get("message");
        
        String agent = (String)request.get("agent");
        String documentText = (String) request.get("documentText");
        
        @SuppressWarnings("unchecked")
        List<Map<String, String>> history =
                (List<Map<String, String>>) request.get("history");
        
        System.out.println("Selected Agent: " + agent);
        System.out.println("User Message: " + prompt);

        return outputStream -> {

            geminiService.generateResponseStream(prompt, agent,history,documentText, text -> {

                try {
                    outputStream.write(text.getBytes("UTF-8"));
                    outputStream.flush();

                } catch (java.io.IOException e) {
                    throw new RuntimeException(e);
                }

            });

        };
    }
}
