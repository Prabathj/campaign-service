package com.msms.campaign_service.campaign.domain;
import com.msms.campaign_service.error.InvalidCampaignStateException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "campaign")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Campaign {
    @Id
    @Column(name = "campaign_key",nullable = false, length = 30)
    private String campaignKey;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "customer_id", nullable = false, length = 100)
    private String customerId;

    @Column(name = "account_id", nullable = false,length = 30)
    private String accountId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "sender_id", nullable = false, length = 50)
    private String senderId;

    @Column(name = "message_text", nullable = false, columnDefinition = "text")
    private String messageText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private CampaignStatus status;

    @Column(name = "s3_object_key", nullable = false, length = 1024)
    private String s3ObjectKey;

    @Column(name="s3_version_id",length = 1024)
    private String s3VersionId;

    @Column(name = "total_records", nullable = false)
    private Long totalRecords=0L;

    @Column(name = "valid_records", nullable = false)
    private Long validRecords=0L;

    @Column(name = "invalid_records", nullable = false)
    private Long invalidRecords=0L;

    @Column(name = "executed_records", nullable = false)
    private Long executedRecords=0L;

    @Column(name = "estimated_cost", precision = 19, scale = 4)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 19, scale = 4)
    private BigDecimal actualCost;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "reservation_id")
    private UUID reservationId;

    @Column(name = "reservation_request_id")
    private UUID reservationRequestId;

    @Column(name = "execution_attempt_id")
    private UUID executionAttemptId;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public static Campaign create(
            String campaignKey,
            String customerId,
            String accountId,
            String name,
            String senderId,
            String messageText,
            String currency) {

        Campaign campaign = new Campaign();
        campaign.campaignKey = campaignKey;
        campaign.customerId = customerId;
        campaign.accountId = accountId;
        campaign.name = name;
        campaign.senderId = senderId;
        campaign.messageText = messageText;
        campaign.currency = currency;
        campaign.status = CampaignStatus.CREATED;

        // Upload service will use this exact key for the presigned URL.
        campaign.s3ObjectKey =
                "campaigns/" + campaign.campaignKey + "/recipients.csv";

        return campaign;
    }


    @PrePersist
    public void onCreate(){
        Instant now=Instant.now();
        this.createdAt=now;
        this.updatedAt=now;
    }

    @PreUpdate
    public void onUpdate(){
        this.updatedAt=Instant.now();
    }
    //TODO: all following methods do update on optimistic lock based record, so we need to handle the exception properly
    public void markUploaded(String s3VersionId){

        if(status==CampaignStatus.UPLOADED){
            return;
        }

        if(status != CampaignStatus.CREATED){
            throw new InvalidCampaignStateException(
                    "Cannot confirm upload for campaign in status " + status
            );
        }

        if(s3VersionId == null || s3VersionId.isBlank()
                || s3VersionId.equals("null")
        ){
            throw new IllegalArgumentException(
                    "A versioned S3 upload is required"
            );
        }

        status= CampaignStatus.UPLOADED;
        this.s3VersionId=s3VersionId;
    }

    public void markProcessing(){
        if(status== CampaignStatus.PROCESSING){
            return;
        }

        if(status!=CampaignStatus.UPLOADED) {
            throw new InvalidCampaignStateException(
              "Cannot process campaign in status "+ status
            );
        }

        if(s3VersionId ==null || s3VersionId.isBlank()
            || s3VersionId.equals("null")
        ){
            throw new InvalidCampaignStateException(
                    "Campaign does not have a confirmed S3 file version"
            );
        }

        status=CampaignStatus.PROCESSING;
        failureReason=null;
    }

    public void markReady(
            long totalRecords,
            long validRecords,
            long invalidRecords,
            BigDecimal estimatedCost,
            String currency
    ){
        if(status != CampaignStatus.PROCESSING){
            throw new InvalidCampaignStateException(
                    "Cannot complete processing for campaign in status " + status
            );
        }

        if(totalRecords <0 || validRecords <0 || invalidRecords <0
                || totalRecords != (validRecords+invalidRecords)
        ){
            throw new IllegalArgumentException( "Invalid campaign processing counts");
        }

        if(estimatedCost == null || estimatedCost.signum()<0){
            throw new IllegalArgumentException("Estimated cost must be zero or greater");
        }

        if(!this.currency.equals(currency)){
            throw new IllegalArgumentException(
                    "Estimated currency does not match campaign currency"
            );
        }

        this.totalRecords = totalRecords;
        this.validRecords = validRecords;
        this.invalidRecords = invalidRecords;
        this.estimatedCost = estimatedCost;
        this.status = CampaignStatus.READY;
        this.failureReason= null;
    }

    public void markProcessingFailed(String reason){
        if(status!= CampaignStatus.PROCESSING){
            throw new IllegalStateException(
                    "Cannot fail processing for campaign in status " + status
            );
        }

        if(reason == null || reason.isBlank()){
            throw new IllegalArgumentException(
                    "Processing failure reason is required"
            );
        }
        status= CampaignStatus.FAILED;
        failureReason= reason.substring(0,Math.min(reason.length(),1000));
    }

    public UUID beginCreditReservation(){

        if(this.status == CampaignStatus.RESERVATION_PENDING){
            if(reservationRequestId == null){
                throw new IllegalStateException(
                        "Pending reservation has no request ID"
                );
            }
            return reservationRequestId;
        }

        if(this.status != CampaignStatus.READY){
            throw new InvalidCampaignStateException(
                    "Cannot reserve credit for campaign in status " + status
            );
        }

        if(estimatedCost ==null || estimatedCost.signum() <0){
            throw new IllegalStateException(
                    "Campaign must have a valid estimated cost"
            );
        }

        this.status = CampaignStatus.RESERVATION_PENDING;
        this.reservationRequestId = UUID.randomUUID();

        return this.reservationRequestId;
    }

    public boolean completeCreditReservation(
            UUID reservationRequestId,
            UUID reservationId
    ){
        if(reservationId==null || reservationRequestId==null){
            throw new IllegalArgumentException(
                    "Reservation request ID and reservation ID are required"
            );
        }

        if(!reservationRequestId.equals(this.reservationRequestId)){
            throw new InvalidCampaignStateException(
                    "Reservation request ID does not match"
            );
        }

        // If reservation request retry and account service returned the same reservation ID, we can safely ignore it.
        if (this.reservationId != null) {
            if (!this.reservationId.equals(reservationId)) {
                throw new InvalidCampaignStateException(
                        "Campaign already has a different reservation");
            }

            return false;
        }

        if(status!= CampaignStatus.RESERVATION_PENDING){
            throw new InvalidCampaignStateException(
                    "Cannot complete reservation for campaign in status " + status
            );
        }

        this.status= CampaignStatus.QUEUED;
        this.reservationId= reservationId;
        return true;
    }
}