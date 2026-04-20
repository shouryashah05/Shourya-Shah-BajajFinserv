package com.healthrx.hiring.model;

public class GenerateWebhookRequest {
    public String name;
    public String regNo;
    public String email;

    public GenerateWebhookRequest(String name, String regNo, String email) {
        this.name = name;
        this.regNo = regNo;
        this.email = email;
    }

    public GenerateWebhookRequest() {
    }
}
