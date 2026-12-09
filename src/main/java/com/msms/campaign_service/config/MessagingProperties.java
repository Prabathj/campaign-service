package com.msms.campaign_service.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "app.messaging")
public record MessagingProperties(
    @NotBlank
    String processingTopic,

    @NotBlank
    String executionRequestedQueue
){
}
