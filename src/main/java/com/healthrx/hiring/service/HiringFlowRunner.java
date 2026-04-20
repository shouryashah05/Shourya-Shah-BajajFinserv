package com.healthrx.hiring.service;

import com.healthrx.hiring.model.GenerateWebhookRequest;
import com.healthrx.hiring.model.GenerateWebhookResponse;
import com.healthrx.hiring.model.SubmitSolutionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HiringFlowRunner {

    private final RestTemplate restTemplate;

    @Value("${app.candidate.name}")
    private String name;

    @Value("${app.candidate.regNo}")
    private String regNo;

    @Value("${app.candidate.email}")
    private String email;

    @Value("${app.api.generateWebhook}")
    private String generateWebhookUrl;

    @Value("${app.sql.question1}")
    private String question1;

    @Value("${app.sql.question2}")
    private String question2;

    public HiringFlowRunner(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void execute() {
        System.out.println("\n=== Executing Hiring Flow ===");
        
        // Call generateWebhook
        GenerateWebhookResponse response = generateWebhook();
        String webhook = response.webhook;
        String token = response.accessToken;
        
        System.out.println("✓ Webhook: " + webhook);
        System.out.println("✓ Token: " + token);
        
        // Decide question based on odd/even
        boolean isOdd = isOddRegNo();
        String sqlAnswer = isOdd ? question1 : question2;
        System.out.println("✓ Using " + (isOdd ? "Question 1 (ODD)" : "Question 2 (EVEN)"));
        
        // Submit answer
        submitAnswer(webhook, token, sqlAnswer);
        System.out.println("✓ Done\n");
    }

    private GenerateWebhookResponse generateWebhook() {
        GenerateWebhookRequest req = new GenerateWebhookRequest(name, regNo, email);
        ResponseEntity<GenerateWebhookResponse> res = 
            restTemplate.postForEntity(generateWebhookUrl, req, GenerateWebhookResponse.class);
        return res.getBody();
    }

    private void submitAnswer(String webhook, String token, String sqlAnswer) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);
        
        SubmitSolutionRequest req = new SubmitSolutionRequest(sqlAnswer);
        HttpEntity<SubmitSolutionRequest> entity = new HttpEntity<>(req, headers);
        
        ResponseEntity<String> res = restTemplate.postForEntity(webhook, entity, String.class);
        System.out.println("✓ Response Status: " + res.getStatusCode());
    }

    private boolean isOddRegNo() {
        String digits = regNo.replaceAll("\\D", "");
        int lastTwo = Integer.parseInt(digits.substring(digits.length() - 2));
        return lastTwo % 2 != 0;
    }
}
