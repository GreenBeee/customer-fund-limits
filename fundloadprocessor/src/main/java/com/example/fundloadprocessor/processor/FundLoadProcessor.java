package com.example.fundloadprocessor.processor;

import com.example.fundloadmodel.FundLoadRequest;
import com.example.fundloadmodel.FundLoadResponse;
import com.example.fundloadprocessor.config.properties.KafkaTopicProperties;
import com.example.fundloadprocessor.service.FundLoadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.support.serializer.JsonSerde;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FundLoadProcessor {

    private final FundLoadService fundLoadService;
    private final KafkaTopicProperties kafkaTopicProperties;

    @Autowired
    public void buildPipeline(StreamsBuilder builder) {
        KStream<String, FundLoadRequest> input = builder.stream(
                kafkaTopicProperties.getRequestTopic(),
                Consumed.with(Serdes.String(), new JsonSerde<>(FundLoadRequest.class))
        );

        KStream<String, FundLoadResponse> processed = input
                .mapValues(request -> fundLoadService.process(request)
                        .map(accepted -> new FundLoadResponse(request.getId(), request.getCustomerId(), accepted))
                        .orElse(null)
                ).filter((key, response) -> response != null);

        processed.to(
                kafkaTopicProperties.getResponseTopic(),
                Produced.with(Serdes.String(), new JsonSerde<>(FundLoadResponse.class))
        );
    }
}
