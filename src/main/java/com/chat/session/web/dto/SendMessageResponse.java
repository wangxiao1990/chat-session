package com.chat.session.web.dto;

import com.chat.session.model.ChatMessage;

public class SendMessageResponse {

    private ChatMessage userMessage;
    private ChatMessage assistantMessage;

    public SendMessageResponse() {
    }

    public SendMessageResponse(ChatMessage userMessage, ChatMessage assistantMessage) {
        this.userMessage = userMessage;
        this.assistantMessage = assistantMessage;
    }

    public ChatMessage getUserMessage() {
        return userMessage;
    }

    public void setUserMessage(ChatMessage userMessage) {
        this.userMessage = userMessage;
    }

    public ChatMessage getAssistantMessage() {
        return assistantMessage;
    }

    public void setAssistantMessage(ChatMessage assistantMessage) {
        this.assistantMessage = assistantMessage;
    }
}
