package com.msms.campaign_service.campaign.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCampaignRequest(

        @NotBlank
        @Size(max = 30)
        String accountId,

        @NotBlank
        @Size(max=50)
        String senderId,

        @NotBlank
        @Size(max = 1600)
        String messageText,

        @NotBlank
        @Size(max = 30)
        String name,

        @NotBlank
        @Pattern(
                regexp = "[A-Z]{3}",
                message = "Currency must be three uppercase letters"
        )
        String currency
){
}
