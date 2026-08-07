package com.chat.session.web.dto;

import com.chat.session.model.ChatMessage;

import java.util.List;

public class ConversationHistoryResponse {

    private List<ChatMessage> messages;

    public ConversationHistoryResponse() {
    }

    public ConversationHistoryResponse(List<ChatMessage> messages) {
        this.messages = messages;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }
}
