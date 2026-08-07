package com.chat.session.web.dto;

public class MockApiResponse {

    private String reply;
    private String error;

    public MockApiResponse() {
    }

    public MockApiResponse(String reply, String error) {
        this.reply = reply;
        this.error = error;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
