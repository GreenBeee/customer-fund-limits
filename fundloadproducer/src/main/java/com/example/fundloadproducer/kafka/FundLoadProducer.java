package com.example.fundloadproducer.kafka;

import com.example.fundloadmodel.FundLoadRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundLoadProducer {

    private final KafkaTemplate<String, FundLoadRequest> kafkaTemplate;

    @Value("${fund-load.kafka.request-topic}")
    private String requestTopic;

    /**
     * Send a FundLoadRequest to the Kafka topic and log the result.
     * @param request
     */
    public void sendRequest(FundLoadRequest request) {
        try {
            CompletableFuture<SendResult<String, FundLoadRequest>> future =
                    kafkaTemplate.send(requestTopic, request.getId(), request);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to send message - ID: {}, Customer: {}, Topic: {}",
                            request.getId(),
                            request.getCustomerId(),
                            requestTopic,
                            ex);
                } else {
                    log.debug("Successfully sent message - ID: {}, Topic: {}, Partition: {}, Offset: {}",
                            request.getId(),
                            requestTopic,
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.error("Exception sending message to Kafka - ID: {}, Customer: {}",
                    request.getId(), request.getCustomerId(), e);
            throw new RuntimeException("Failed to send message to Kafka", e);
        }
    }
}