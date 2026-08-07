package com.chat.session.service;

import com.chat.session.model.ChatMessage;
import com.chat.session.model.ChatSession;
import com.chat.session.web.dto.*;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryChatSessionService implements ChatSessionService {

    private static final String EXTERNAL_GENERATE_URL = "https://chat-session-challenge.parloa-sandbox.workers.dev/generate?token=BzkYZ96hmANZk4LHlzBIyg";
    private static final int MAX_MESSAGES = 50;

    private final Map<String, ChatSession> sessions = new ConcurrentHashMap<>();
    private final RestTemplate restTemplate;

    public InMemoryChatSessionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public CreateSessionResponse createSession() {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, new ChatSession(sessionId));
        return new CreateSessionResponse(sessionId);
    }

    @Override
    public SendMessageResponse sendMessage(String sessionId, SendMessageRequest request) {
        ChatSession session = getSessionOrThrow(sessionId);
        validateMessageContent(request);

        ChatMessage userMessage = new ChatMessage("user", request.getContent());
        if (session.getMessageCount() + 1 > MAX_MESSAGES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message limit exceeded: got " + (session.getMessageCount() + 1) + ", max is " + MAX_MESSAGES);
        }
        session.addMessage(userMessage);
        ChatMessage assistantMessage = callMockApi(session.getMessages());
        session.addMessage(assistantMessage);

        return new SendMessageResponse(userMessage, assistantMessage);
    }

    @Override
    public ConversationHistoryResponse getHistory(String sessionId) {
        ChatSession session = getSessionOrThrow(sessionId);
        return new ConversationHistoryResponse(session.getMessages());
    }

    @Override
    public void endSession(String sessionId) {
        if (sessions.remove(sessionId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found: " + sessionId);
        }
    }

    private ChatSession getSessionOrThrow(String sessionId) {
        ChatSession session = sessions.get(sessionId);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat session not found: " + sessionId);
        }
        return session;
    }

    private void validateMessageContent(SendMessageRequest request) {
        if (request == null || request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message content must not be empty");
        }
    }

    private ChatMessage callMockApi(List<ChatMessage> messages) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<MockApiRequest> payload = new HttpEntity<>(new MockApiRequest(messages), headers);

        try {
            ResponseEntity<MockApiResponse> response = restTemplate.postForEntity(EXTERNAL_GENERATE_URL, payload, MockApiResponse.class);
            MockApiResponse apiResponse = response.getBody();
            if (apiResponse == null || apiResponse.getReply() == null) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Empty response from text generation service");
            }
            return new ChatMessage("assistant", apiResponse.getReply());
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getResponseBodyAsString());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Text generation service returned an error", e);
        }
    }
}
