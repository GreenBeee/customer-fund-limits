package com.example.fundloadprocessor.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "fund-load.kafka")
public class KafkaTopicProperties {
    private String requestTopic;
    private String responseTopic;
}
