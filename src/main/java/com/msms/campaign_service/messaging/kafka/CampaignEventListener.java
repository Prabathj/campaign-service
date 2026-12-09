package com.msms.campaign_service.messaging.kafka;

import com.msms.campaign_service.campaign.application.CampaignEventHandler;
import com.msms.campaign_service.error.InvalidCampaignStateException;
import com.msms.campaign_service.messaging.contract.CampaignReady;
import com.msms.campaign_service.messaging.contract.CampaignFileProcessingFailed;
import com.msms.campaign_service.messaging.contract.EventEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CampaignEventListener {

    private final CampaignEventHandler eventHandler;

    @KafkaListener(
            topics = "${app.messaging.ready-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @RetryableTopic(
            attempts = "${app.messaging.retry.max-attempts}",
            backOff = @BackOff(
                    delay = 1000,
                    multiplier = 2.0,
                    maxDelay = 5000),
            retryTopicSuffix = "-retry",
            dltTopicSuffix = ".DLT",
            autoCreateTopics = "false",
            kafkaTemplate = "kafkaTemplate",
            exclude ={
                    IllegalArgumentException.class,
                    InvalidCampaignStateException.class,
                    MessageConversionException.class
            },
            traversingCauses = "true",
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    public void onCampaignReady(EventEnvelope<CampaignReady> event) {

        eventHandler.handleCampaignReady(event);
    }


    @KafkaListener(
            topics = "${app.messaging.processing-failed-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @RetryableTopic(
            attempts = "${app.messaging.retry.max-attempts}",
            backOff = @BackOff(
                    delay = 1000,
                    multiplier = 2.0,
                    maxDelay = 5000
            ),
            retryTopicSuffix = "-retry",
            dltTopicSuffix = ".DLT",
            autoCreateTopics = "false",
            kafkaTemplate = "kafkaTemplate",
            exclude = {
                    IllegalArgumentException.class,
                    InvalidCampaignStateException.class,
                    MessageConversionException.class
            },
            traversingCauses = "true",
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    public void onFileProcessingFailed(
            EventEnvelope<CampaignFileProcessingFailed> event
    ){
        eventHandler.handleProcessingFailed(event);
    }

    /* A successful handler return permits its DLT consumer to  commit offset to DLT topic,
     * while the Kafka record remains until retention removes it.
     */

    @DltHandler
    public void onDlt(
            ConsumerRecord<String,String> record
    ){
        log.error(
                "Campaign event requires investigation: "
                +"topic={}, partition={}, offset={}, key={}",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key()
        );
    }
}
