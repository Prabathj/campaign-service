package com.msms.campaign_service.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class KafkaMessageConverterConfig {

    /**
     * Converts JSON strings from StringDeserializer into the object types
     * declared by @KafkaListener parameters.
     * Spring reads the full generic/non-generic type from the @KafkaListener method parameter
     * (e.g. EventEnvelope<CampaignFileProcessed>) and supplies it to Jackson.
     * This replaces manual JSON parsing in each listener. This required even with non-generic type
     */

    // Spring Boot automatically creates and injects the JsonMapper bean for you

    @Bean
    public RecordMessageConverter kafkaMessageConverter(
            JsonMapper jsonMapper
    ){
        return new StringJacksonJsonMessageConverter(jsonMapper);
    }
}
