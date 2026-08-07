package com.chat.session.web;

import static org.hamcrest.Matchers.containsString;

import com.chat.session.web.dto.MockApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class ChatSessionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        MockApiResponse mockReply = new MockApiResponse();
        mockReply.setReply("Mock assistant reply");

        when(restTemplate.postForEntity(anyString(), any(HttpEntity.class), eq(MockApiResponse.class)))
                .thenReturn(ResponseEntity.ok(mockReply));
    }

    @Test
    void shouldHandleHappyPath() throws Exception {
        String sessionId = createSession();

        mockMvc.perform(post("/chat-sessions/{sessionId}/messages", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Hello, I need help with my order.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userMessage.role").value("user"))
                .andExpect(jsonPath("$.assistantMessage.role").value("assistant"))
                .andExpect(jsonPath("$.assistantMessage.content").value("Mock assistant reply"));

        mockMvc.perform(get("/chat-sessions/{sessionId}/messages", sessionId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].role").value("user"))
                .andExpect(jsonPath("$.messages[1].role").value("assistant"));

        mockMvc.perform(delete("/chat-sessions/{sessionId}", sessionId))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundForUnknownSession() throws Exception {
        mockMvc.perform(get("/chat-sessions/{sessionId}/messages", "bad-session"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/chat-sessions/{sessionId}/messages", "bad-session")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Hello\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestForEmptyMessageContent() throws Exception {
        String sessionId = createSession();

        mockMvc.perform(post("/chat-sessions/{sessionId}/messages", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Message content must not be empty"));
    }

    @Test
    void shouldReturnBadRequestWhenMessageLimitExceeded() throws Exception {
        String sessionId = createSession();

        for (int i = 1; i <= 25; i++) {
            mockMvc.perform(post("/chat-sessions/{sessionId}/messages", sessionId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(String.format("{\"content\": \"Message %d\"}", i)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/chat-sessions/{sessionId}/messages", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"overflow\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Message limit exceeded")));

        verify(restTemplate, times(25)).postForEntity(anyString(), any(HttpEntity.class), eq(MockApiResponse.class));
    }

    private String createSession() throws Exception {
        String response = mockMvc.perform(post("/chat-sessions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(response);
        return root.get("sessionId").asString();
    }
}
