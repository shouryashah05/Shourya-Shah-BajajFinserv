package com.healthrx.hiring.service;

import com.healthrx.hiring.model.GenerateWebhookRequest;
import com.healthrx.hiring.model.GenerateWebhookResponse;
import com.healthrx.hiring.model.SubmitSolutionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class HiringFlowRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(HiringFlowRunner.class);

    private final RestTemplate restTemplate;

    @Value("${app.candidate.name}")
    private String name;

    @Value("${app.candidate.regNo}")
    private String regNo;

    @Value("${app.candidate.email}")
    private String email;

    @Value("${app.endpoints.generateWebhook}")
    private String generateWebhookUrl;

    @Value("${app.sql.question1}")
    private String question1Query;

    @Value("${app.sql.question2}")
    private String question2Query;

    public HiringFlowRunner(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        GenerateWebhookResponse webhookResponse = generateWebhook();

        String finalQuery = isOddLastTwoDigits(regNo) ? question1Query : question2Query;
        log.info("Using SQL answer for {} regNo {}", isOddLastTwoDigits(regNo) ? "odd" : "even", regNo);

        submitFinalQuery(webhookResponse.webhook(), webhookResponse.accessToken(), finalQuery);
    }

    private GenerateWebhookResponse generateWebhook() {
        GenerateWebhookRequest payload = new GenerateWebhookRequest(name, regNo, email);
        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.postForEntity(generateWebhookUrl, payload, GenerateWebhookResponse.class);

        GenerateWebhookResponse body = response.getBody();
        if (body == null || body.webhook() == null || body.accessToken() == null) {
            throw new IllegalStateException("generateWebhook response missing webhook or accessToken");
        }

        log.info("Webhook generated successfully: {}", body.webhook());
        return body;
    }

    private void submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, accessToken);

        HttpEntity<SubmitSolutionRequest> request =
                new HttpEntity<>(new SubmitSolutionRequest(finalQuery), headers);

        ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);
        HttpStatusCode status = response.getStatusCode();

        log.info("Submission completed with status: {}", status.value());
        if (!status.is2xxSuccessful()) {
            throw new IllegalStateException("Submission failed with status " + status.value());
        }
    }

    private boolean isOddLastTwoDigits(String regNoValue) {
        String digitsOnly = regNoValue.replaceAll("\\D", "");
        if (digitsOnly.length() < 2) {
            throw new IllegalArgumentException("regNo must contain at least two digits");
        }

        int lastTwo = Integer.parseInt(digitsOnly.substring(digitsOnly.length() - 2));
        return lastTwo % 2 != 0;
    }
}
