package com.msms.campaign_service.campaign.repository;

import com.msms.campaign_service.campaign.domain.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign,String> {

    Optional<Campaign> findCampaignByCampaignKeyAndCustomerId(
            String campaignKey,
            String campaignId
    );
}
