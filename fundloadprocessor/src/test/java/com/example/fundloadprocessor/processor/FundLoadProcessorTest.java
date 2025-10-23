package com.example.fundloadprocessor.processor;

import com.example.fundloadmodel.FundLoadRequest;
import com.example.fundloadmodel.FundLoadResponse;
import com.example.fundloadprocessor.service.FundLoadService;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.*;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FundLoadProcessorTest {

    @Mock
    private FundLoadService fundLoadService;

    private TopologyTestDriver testDriver;
    private TestInputTopic<String, FundLoadRequest> inputTopic;
    private TestOutputTopic<String, FundLoadResponse> outputTopic;

    @BeforeEach
    void setUp() {
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "test");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:1234");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, JsonSerde.class);

        StreamsBuilder builder = new StreamsBuilder();

        builder.stream("fund-load-requests",
                        Consumed.with(Serdes.String(), new JsonSerde<>(FundLoadRequest.class)))
                .mapValues(request -> {
                    Optional<Boolean> result = fundLoadService.process(request);
                    return result.map(accepted ->
                                    new FundLoadResponse(request.getId(), request.getCustomerId(), accepted))
                            .orElse(null);
                })
                .filter((key, response) -> response != null)
                .to("fund-load-responses",
                        Produced.with(Serdes.String(), new JsonSerde<>(FundLoadResponse.class)));

        Topology topology = builder.build();
        testDriver = new TopologyTestDriver(topology, props);

        inputTopic = testDriver.createInputTopic(
                "fund-load-requests",
                Serdes.String().serializer(),
                new JsonSerde<>(FundLoadRequest.class).serializer()
        );

        outputTopic = testDriver.createOutputTopic(
                "fund-load-responses",
                Serdes.String().deserializer(),
                new JsonSerde<>(FundLoadResponse.class).deserializer()
        );
    }

    @AfterEach
    void tearDown() {
        if (testDriver != null) {
            testDriver.close();
        }
    }

    @Test
    void testProcessAcceptedTransaction() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$1000.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(fundLoadService.process(any())).thenReturn(Optional.of(true));

        inputTopic.pipeInput("1", request);

        assertFalse(outputTopic.isEmpty());
        FundLoadResponse response = outputTopic.readValue();

        assertEquals("1", response.getId());
        assertEquals("100", response.getCustomerId());
        assertTrue(response.isAccepted());
    }

    @Test
    void testProcessRejectedTransaction() {
        FundLoadRequest request = new FundLoadRequest(
                "2", "100", "$6000.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(fundLoadService.process(any())).thenReturn(Optional.of(false));

        inputTopic.pipeInput("2", request);

        assertFalse(outputTopic.isEmpty());
        FundLoadResponse response = outputTopic.readValue();

        assertEquals("2", response.getId());
        assertFalse(response.isAccepted());
    }

    @Test
    void testProcessDuplicateTransaction() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$1000.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(fundLoadService.process(any())).thenReturn(Optional.empty());

        inputTopic.pipeInput("1", request);

        assertTrue(outputTopic.isEmpty());
    }
}