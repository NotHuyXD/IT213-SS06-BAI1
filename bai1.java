package com.example.demo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatStreamController {

    private final ChatClient chatClient;

    public ChatStreamController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/ai/stream")
    public Flux<String> streamChat(@RequestParam(value = "message", defaultValue = "Hãy viết một bài thơ ngắn về lập trình viên.") String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }
}