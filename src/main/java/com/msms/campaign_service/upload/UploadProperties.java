package com.msms.campaign_service.upload;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix ="app.upload")
public record UploadProperties(
        String bucket,
        Duration urlValidity
) {
    public UploadProperties{
        if(bucket == null || bucket.isBlank()){
            throw new IllegalArgumentException(
                    "app.upload.bucket must be configured"
            );
        }

        if(urlValidity ==null
            || urlValidity.isZero()
            || urlValidity.isNegative()
            ||urlValidity.compareTo(Duration.ofHours(1)) >0
        ){
            throw new IllegalArgumentException(
                    "app.upload.url-validity must be positive and at most 1 hour");
        }
    }
}
