package com.msms.campaign_service.error;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class CampaignFileNotUploadedException extends RuntimeException{
    public CampaignFileNotUploadedException() {
        super("Campaign recipient file has not been uploaded");
    }
}
