package com.example.fundloadproducer.service;

import com.example.fundloadmodel.FundLoadRequest;
import com.example.fundloadproducer.kafka.FundLoadProducer;
import com.example.fundloadproducer.model.FileProcessingResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
@Slf4j
@Service
@RequiredArgsConstructor
public class FundLoadProcessorService {

    private final FundLoadProducer producer;
    private final ObjectMapper objectMapper;

    /**
     * Read and validate a file input stream and send each line as a FundLoadRequest to the Kafka topic.
     * @param inputStream file input stream
     * @return statistics about the file processing
     * @throws IOException
     */
    public FileProcessingResult processFile(InputStream inputStream) throws IOException {
        int totalLines = 0;
        int successCount = 0;
        int failureCount = 0;

        log.info("Starting file processing");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                totalLines++;

                if (line.trim().isEmpty()) {
                    log.debug("Skipping empty line at line number: {}", lineNumber);
                    continue;
                }

                try {
                    log.debug("Processing line {}: {}", lineNumber, line);
                    var request = objectMapper.readValue(line, FundLoadRequest.class);

                    validateRequest(request, lineNumber);

                    producer.sendRequest(request);
                    successCount++;

                    log.debug("Successfully sent request from line {} - ID: {}",
                            lineNumber, request.getId());

                } catch (JsonProcessingException e) {
                    failureCount++;
                    log.error("JSON parsing error at line {}: {} - Content: {}",
                            lineNumber, e.getMessage(), line, e);
                } catch (IllegalArgumentException e) {
                    failureCount++;
                    log.error("Validation error at line {}: {} - Content: {}",
                            lineNumber, e.getMessage(), line);
                } catch (Exception e) {
                    failureCount++;
                    log.error("Unexpected error processing line {}: {}",
                            lineNumber, line, e);
                }
            }

            log.info("File processing completed - Total: {}, Success: {}, Failed: {}",
                    totalLines, successCount, failureCount);

            return new FileProcessingResult(totalLines, successCount, failureCount);

        } catch (IOException e) {
            log.error("Failed to read input stream", e);
            throw e;
        }
    }

    private void validateRequest(FundLoadRequest request, int lineNumber) {
        if (request.getId() == null || request.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Missing or empty ID at line " + lineNumber);
        }
        if (request.getCustomerId() == null || request.getCustomerId().trim().isEmpty()) {
            throw new IllegalArgumentException("Missing or empty customer ID at line " + lineNumber);
        }
        if (request.getLoadAmount() == null || request.getLoadAmount().trim().isEmpty()) {
            throw new IllegalArgumentException("Missing or empty load amount at line " + lineNumber);
        }
        if (request.getDateTime() == null) {
            throw new IllegalArgumentException("Missing date time at line " + lineNumber);
        }
    }
}

