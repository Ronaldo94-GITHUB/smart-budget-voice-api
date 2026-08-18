package com.smartbudget.controller;

import com.smartbudget.dto.ChatRequest;
import com.smartbudget.dto.ChatResponse;
import com.smartbudget.service.AiAssistantService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService service;

    public AiController(
            AiAssistantService service
    ) {
        this.service = service;
    }

    @PostMapping("/chat")
    public ChatResponse chat(
            @Valid
            @RequestBody ChatRequest request
    ) {

        String response =
                service.respond(
                        request.message()
                );

        return new ChatResponse(response);
    }
}