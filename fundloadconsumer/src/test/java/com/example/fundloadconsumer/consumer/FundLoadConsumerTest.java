package com.example.fundloadconsumer.consumer;

import com.example.fundloadmodel.FundLoadResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class FundLoadConsumerTest {

    private FundLoadConsumer consumer;
    private ObjectMapper objectMapper;
    private Path testOutputFile;

    @BeforeEach
    void setUp() throws IOException {
        objectMapper = new ObjectMapper();
        consumer = new FundLoadConsumer(objectMapper);

        testOutputFile = Files.createTempFile("test-output", ".txt");
        ReflectionTestUtils.setField(consumer, "outputFilePath", testOutputFile.toString());
    }

    @AfterEach
    void tearDown() throws IOException {
        if (Files.exists(testOutputFile)) {
            Files.delete(testOutputFile);
        }
    }

    @Test
    void testConsume_WritesToFile() throws IOException {
        FundLoadResponse response = new FundLoadResponse("123", "456", true);

        consumer.consume(response);

        List<String> lines = Files.readAllLines(testOutputFile);
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).contains("123"));
        assertTrue(lines.get(0).contains("456"));
        assertTrue(lines.get(0).contains("true"));
    }

    @Test
    void testConsume_AppendsMultipleResponses() throws IOException {
        FundLoadResponse response1 = new FundLoadResponse("123", "456", true);
        FundLoadResponse response2 = new FundLoadResponse("124", "456", false);

        consumer.consume(response1);
        consumer.consume(response2);

        List<String> lines = Files.readAllLines(testOutputFile);
        assertEquals(2, lines.size());
    }

    @Test
    void testConsume_IgnoresNullResponse() throws IOException {
        consumer.consume(null);

        List<String> lines = Files.readAllLines(testOutputFile);
        assertEquals(0, lines.size());
    }

    @Test
    void testConsume_IgnoresResponseWithNullId() throws IOException {
        FundLoadResponse response = new FundLoadResponse(null, "456", true);

        consumer.consume(response);

        List<String> lines = Files.readAllLines(testOutputFile);
        assertEquals(0, lines.size());
    }
}