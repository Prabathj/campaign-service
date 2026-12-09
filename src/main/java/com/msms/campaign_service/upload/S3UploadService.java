package com.msms.campaign_service.upload;

import com.msms.campaign_service.error.CampaignFileNotUploadedException;
import io.awspring.cloud.s3.S3Template;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URL;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class S3UploadService {
    private final S3Template s3Template;
    private final UploadProperties properties;
    private final S3Client s3Client;

    public PresignedUpload createUploadUrl(String objectKey){
        if(objectKey==null || objectKey.isBlank()){
            throw new IllegalArgumentException(
                    "S3 object key must not be blank");
        }

        Instant expiresAt =Instant.now()
                .plus(properties.urlValidity());

        URL url=s3Template.createSignedPutURL(
                properties.bucket(),
                objectKey,
                properties.urlValidity(),
                null,
                "text/csv"
        );
        return PresignedUpload.builder()
                .url(url.toExternalForm())
                .expiresAt(expiresAt)
                .requiredHeaders(Map.of("Content-type", List.of("text/csv")))
                .build();
    }

    public boolean objectExist(String objectKey){
        return s3Template.objectExists(
                properties.bucket(),
                objectKey
        );
    }

    public String getUploadedVersion(String objectKey){
        try {

            if (objectKey == null || objectKey.isBlank()) {
                throw new IllegalArgumentException(
                        "S3 object key must not be blank");
            }

            var response = s3Client.headObject(
                    HeadObjectRequest.builder()
                            .bucket(properties.bucket())
                            .key(objectKey)
                            .build()
            );
            String versionId = response.versionId();

            if (versionId == null || versionId.isBlank()
                    || versionId.equals("null")
            ) {
                throw new IllegalStateException(
                        "Uploaded object has no version ID; "
                                + "enable bucket versioning and upload again"
                );
            }
            return versionId;
        }catch (S3Exception exception){
            if(exception.statusCode() == 404){
                throw new CampaignFileNotUploadedException();
            }

            throw exception;
        }
    }

}
