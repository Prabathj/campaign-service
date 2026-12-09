package com.msms.campaign_service.campaign.application;

import com.msms.campaign_service.campaign.repository.CampaignRepository;
import com.msms.campaign_service.idempotency.ConsumedEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CampaignEventHandlerTest {

    @Mock
    private CampaignRepository campaignRepository;
    @Mock
    private ConsumedEventRepository consumedEventRepository;

    @InjectMocks
    private CampaignEventHandler campaignEventHandler;

    @Test
    void handleFileProcessedTest(){

    }
}
