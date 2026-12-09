package com.msms.campaign_service.outbox;

import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {
    private final KafkaTemplate<String,String> kafkaTemplate;
    private final SqsTemplate sqsTemplate;

    public void publish(OutboxMessage message) throws Exception {

        switch(message.getDestination()){

            case OutboxDestination.KAFKA ->
                    kafkaTemplate.send(
                            message.getDestinationName(),           //Topic
                            message.getCampaignKey(),               //Key
                            message.getPayload()                    //Value
                    ).get(10, TimeUnit.SECONDS);

            case OutboxDestination.SQS ->
                sqsTemplate.sendAsync(
                        message.getDestinationName(),
                        message.getPayload()
                ).get(10,TimeUnit.SECONDS);
        }

    }
}
