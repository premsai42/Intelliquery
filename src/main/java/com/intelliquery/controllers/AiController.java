package com.intelliquery.controllers;

import com.intelliquery.dto.ChatRequest;
import com.intelliquery.dto.ChatResponse;
import com.intelliquery.services.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request,
                                             @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(aiService.chat(request, principal != null ? principal.getUsername() : "anonymous"));
    }
}
