package com.chat.session.web;

import com.chat.session.web.dto.ConversationHistoryResponse;
import com.chat.session.web.dto.CreateSessionResponse;
import com.chat.session.web.dto.SendMessageRequest;
import com.chat.session.web.dto.SendMessageResponse;
import com.chat.session.service.ChatSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat-sessions")
public class ChatSessionController {

    private final ChatSessionService chatSessionService;

    public ChatSessionController(ChatSessionService chatSessionService) {
        this.chatSessionService = chatSessionService;
    }

    @PostMapping
    public ResponseEntity<CreateSessionResponse> createSession() {
        CreateSessionResponse response = chatSessionService.createSession();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{sessionId}/messages")
    public ResponseEntity<SendMessageResponse> sendMessage(
            @PathVariable String sessionId,
            @RequestBody SendMessageRequest request) {
        SendMessageResponse response = chatSessionService.sendMessage(sessionId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/messages")
    public ResponseEntity<ConversationHistoryResponse> getConversationHistory(@PathVariable String sessionId) {
        ConversationHistoryResponse response = chatSessionService.getHistory(sessionId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> endSession(@PathVariable String sessionId) {
        chatSessionService.endSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
