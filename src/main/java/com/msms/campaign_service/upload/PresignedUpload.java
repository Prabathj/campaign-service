package com.msms.campaign_service.upload;

import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.Map;

//Return the signed headers as well as the URL, so the client knows exactly what to send.
@Builder
public record PresignedUpload(
        String url,
        Instant expiresAt,
        Map<String, List<String>> requiredHeaders
) {
}
