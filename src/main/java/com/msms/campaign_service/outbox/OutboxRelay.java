package com.msms.campaign_service.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private final OutboxPublisherService publisherService;

    @Scheduled(
            fixedDelayString = "${app.outbox.poll-delay-ms}"
    )
    public void publishPending(){

        try {
            for (int i = 0; i < 20; i++) {
                if (!publisherService.publishNext()) {
                    break;
                }
            }
        }catch(RuntimeException exception){
            log.error("Outbox relay invocation failed",exception);
        }

    }

}
