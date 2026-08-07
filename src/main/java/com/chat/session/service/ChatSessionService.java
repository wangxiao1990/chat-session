package com.chat.session.service;

import com.chat.session.web.dto.ConversationHistoryResponse;
import com.chat.session.web.dto.CreateSessionResponse;
import com.chat.session.web.dto.SendMessageRequest;
import com.chat.session.web.dto.SendMessageResponse;

public interface ChatSessionService {

    CreateSessionResponse createSession();

    SendMessageResponse sendMessage(String sessionId, SendMessageRequest request);

    ConversationHistoryResponse getHistory(String sessionId);

    void endSession(String sessionId);
}
