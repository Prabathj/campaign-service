package com.msms.campaign_service.campaign.application;

import com.msms.campaign_service.account.AccountClient;
import com.msms.campaign_service.account.CreditReservationResponse;
import com.msms.campaign_service.account.ReserveCreditRequest;
import com.msms.campaign_service.campaign.api.dto.CampaignResponse;
import com.msms.campaign_service.campaign.api.dto.CreateCampaignRequest;
import com.msms.campaign_service.campaign.api.dto.CreateCampaignResponse;
import com.msms.campaign_service.campaign.domain.Campaign;
import com.msms.campaign_service.campaign.domain.CampaignStatus;
import com.msms.campaign_service.campaign.repository.CampaignRepository;
import com.msms.campaign_service.config.MessagingProperties;
import com.msms.campaign_service.error.CampaignFileNotUploadedException;
import com.msms.campaign_service.error.CampaignNotFoundException;
import com.msms.campaign_service.error.InvalidCampaignStateException;
import com.msms.campaign_service.messaging.contract.CampaignProcessingRequested;
import com.msms.campaign_service.outbox.OutboxDestination;
import com.msms.campaign_service.outbox.OutboxService;
import com.msms.campaign_service.upload.PresignedUpload;
import com.msms.campaign_service.upload.S3UploadService;
import com.msms.campaign_service.upload.UploadProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CampaignService {
    private final CampaignRepository campaignRepository;
    private final S3UploadService s3UploadService;
    private final OutboxService outboxService;
    private final MessagingProperties messagingProperties;
    private final UploadProperties uploadProperties;
    private final CampaignCreditReservationService campaignCreditReservationService;
    private final AccountClient accountClient;

    @Transactional
    public CreateCampaignResponse createCampaign(
            String customerId,
            CreateCampaignRequest campaignRequest
    ){
        // TODO: Account ownership/currency validation will be added through AccountClient before exposing this endpoint.

        Campaign campaign=Campaign.create(
                UUID.randomUUID().toString(),
                customerId,
                campaignRequest.accountId(),
                campaignRequest.name(),
                campaignRequest.senderId(),
                campaignRequest.messageText(),
                campaignRequest.currency()
        );
        PresignedUpload presignedUpload= s3UploadService
                .createUploadUrl(campaign.getS3ObjectKey());

        Campaign savedCampaign = campaignRepository.saveAndFlush(campaign);
        return CreateCampaignResponse.builder()
                .campaign(CampaignResponse.from(savedCampaign))
                .uploadUrl(presignedUpload.url())
                .uploadUrlExpiresAt(presignedUpload.expiresAt())
                .requiredHeaders(presignedUpload.requiredHeaders())
                .build();
    }

    @Transactional(readOnly = true)
    public CampaignResponse getCampaign(
            String campaignKey,
            String customerId
    ){

        Campaign campaign=campaignRepository.findCampaignByCampaignKeyAndCustomerId(
                campaignKey,
                customerId
        ).orElseThrow(
                ()-> new CampaignNotFoundException(campaignKey)
        );

        return CampaignResponse.from(campaign);
    }

    @Transactional
    public CampaignResponse confirmUpload(
        String campaignKey,
        String customerId
    ){

        Campaign campaign =campaignRepository.findCampaignByCampaignKeyAndCustomerId(
                campaignKey,
                customerId
        ).orElseThrow(
                ()-> new CampaignNotFoundException(campaignKey)
        );

        if(campaign.getStatus() == CampaignStatus.UPLOADED){
            return CampaignResponse.from(campaign);
        }
        if(campaign.getStatus() != CampaignStatus.CREATED){
            throw new InvalidCampaignStateException(
                    "Cannot confirm upload for campaign in status "
                            + campaign.getStatus()
            );
        }

        if(!s3UploadService.objectExist(campaign.getS3ObjectKey())){
            throw new CampaignFileNotUploadedException();
        }

        String versionId=s3UploadService.getUploadedVersion(campaign.getS3ObjectKey());

        campaign.markUploaded(versionId);
        // The entity is managed: JPA persists the change through dirty checking.
        // Flush also updates the timestamp before mapping the response.
        campaignRepository.flush();

        return CampaignResponse.from(campaign);
    }

    @Transactional
    public CampaignResponse process(
            String customerId,
            String campaignKey
    ){

        Campaign campaign =campaignRepository.findCampaignByCampaignKeyAndCustomerId(campaignKey,customerId)
                .orElseThrow(()->new CampaignNotFoundException(campaignKey));

        if(campaign.getStatus() == CampaignStatus.PROCESSING){
            return CampaignResponse.from(campaign);
        }
        campaign.markProcessing();

        CampaignProcessingRequested event=new CampaignProcessingRequested(
                campaignKey,
                customerId,
                campaign.getAccountId(),
                uploadProperties.bucket(),
                campaign.getS3ObjectKey(),
                campaign.getS3VersionId()
        );

        //TODO: Get this from filter
        String correlationId =UUID.randomUUID().toString();

        outboxService.enqueue(
                campaign.getCampaignKey(),
                CampaignProcessingRequested.EVENT_TYPE,
                OutboxDestination.KAFKA,
                messagingProperties.processingTopic(),
                correlationId,
                event
        );
        campaignRepository.flush();
        return CampaignResponse.from(campaign);
    }

    public CreditReservationResponse start(
            String campaignKey,
            String customerId
    ){

        // Transaction commits before this method returns. Bcz flush() is called in prepareReservation, the reservationId is guaranteed to be persisted before this method returns.
        var reservationSnapshot= campaignCreditReservationService.prepareCreditReservation(
                campaignKey,
                customerId
        );

        //TODO: Add resilience patterns to handle transient failures
        //TODO: Exceptions propagate(Lock exception) handle it properly
        //TODO: Handle Insufficient credit or Uncertain reservation outcome
        CreditReservationResponse response= accountClient.reserveCredit(
                reservationSnapshot.accountId(),
                reservationSnapshot.reservationRequestId().toString(),
                new ReserveCreditRequest(
                        reservationSnapshot.campaignKey(),
                        reservationSnapshot.customerId(),
                        reservationSnapshot.estimatedCost(),
                        reservationSnapshot.currency()
                )
        );

        campaignCreditReservationService.completeReservation(
                reservationSnapshot,
                response
        );
        return response;
    }

}
