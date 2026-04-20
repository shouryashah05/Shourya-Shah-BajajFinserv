package com.healthrx.hiring.model;

public class GenerateWebhookResponse {
    public String webhook;
    public String accessToken;

    public GenerateWebhookResponse() {
    }

    public GenerateWebhookResponse(String webhook, String accessToken) {
        this.webhook = webhook;
        this.accessToken = accessToken;
    }
}
