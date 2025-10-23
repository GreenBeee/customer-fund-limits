package com.example.fundloadconsumer.consumer;

import com.example.fundloadmodel.FundLoadResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundLoadConsumer {

    @Value("${fund-load.output.file.path:output.txt}")
    private String outputFilePath;

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${fund-load.kafka.response-topic}", groupId = "group-1")
    public void consume(@Payload FundLoadResponse response) {
        if (response == null || response.getId() == null) {
            log.warn("Received null or invalid response");
            return;
        }

        try {
            Path outputPath = Paths.get(outputFilePath);

            // Create parent directories if they don't exist
            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }

            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(outputPath.toFile(), true))) {
                writer.write(objectMapper.writeValueAsString(response));
                writer.newLine();
            }

            log.info("Written response to {}: {}", outputFilePath, response);

        } catch (IOException e) {
            log.error("Failed to write response to {}: {}", outputFilePath, response, e);
        }
    }
}