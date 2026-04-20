package com.healthrx.hiring.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record GenerateWebhookRequest(
        @NotBlank String name,
        @NotBlank String regNo,
        @NotBlank @Email String email
) {
}
