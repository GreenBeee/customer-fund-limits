package com.example.fundloadproducer.service;

import com.example.fundloadmodel.FundLoadRequest;
import com.example.fundloadproducer.kafka.FundLoadProducer;
import com.example.fundloadproducer.model.FileProcessingResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FundLoadProcessorServiceTest {

    @Mock
    private FundLoadProducer producer;

    private ObjectMapper objectMapper;

    @InjectMocks
    private FundLoadProcessorService service;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        service = new FundLoadProcessorService(producer, objectMapper);
    }

    @Test
    void testProcessFile_Success() throws IOException {
        String input = """
            {"id":"1","customer_id":"100","load_amount":"$100.00","time":"2000-01-01T00:00:00Z"}
            {"id":"2","customer_id":"100","load_amount":"$200.00","time":"2000-01-01T01:00:00Z"}
            """;

        InputStream inputStream = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        FileProcessingResult result = service.processFile(inputStream);

        assertEquals(2, result.totalLines());
        assertEquals(2, result.successCount());
        assertEquals(0, result.failureCount());
        assertEquals(100.0, result.getSuccessRate());
        verify(producer, times(2)).sendRequest(any(FundLoadRequest.class));
    }

    @Test
    void testProcessFile_WithInvalidJson() throws IOException {
        String input = """
            {"id":"1","customer_id":"100","load_amount":"$100.00","time":"2000-01-01T00:00:00Z"}
            {invalid json}
            {"id":"2","customer_id":"100","load_amount":"$200.00","time":"2000-01-01T01:00:00Z"}
            """;

        InputStream inputStream = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        FileProcessingResult result = service.processFile(inputStream);

        assertEquals(3, result.totalLines());
        assertEquals(2, result.successCount());
        assertEquals(1, result.failureCount());
        verify(producer, times(2)).sendRequest(any(FundLoadRequest.class));
    }

    @Test
    void testProcessFile_SkipsEmptyLines() throws IOException {
        String input = """
            {"id":"1","customer_id":"100","load_amount":"$100.00","time":"2000-01-01T00:00:00Z"}
            
            {"id":"2","customer_id":"100","load_amount":"$200.00","time":"2000-01-01T01:00:00Z"}
            """;

        InputStream inputStream = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        FileProcessingResult result = service.processFile(inputStream);

        assertEquals(3, result.totalLines());
        assertEquals(2, result.successCount());
        verify(producer, times(2)).sendRequest(any(FundLoadRequest.class));
    }

    @Test
    void testProcessFile_CapturesRequestData() throws IOException {
        String input = "{\"id\":\"123\",\"customer_id\":\"456\",\"load_amount\":\"$100.00\",\"time\":\"2000-01-01T00:00:00Z\"}";
        InputStream inputStream = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        ArgumentCaptor<FundLoadRequest> captor = ArgumentCaptor.forClass(FundLoadRequest.class);

        service.processFile(inputStream);

        verify(producer).sendRequest(captor.capture());
        FundLoadRequest captured = captor.getValue();
        assertEquals("123", captured.getId());
        assertEquals("456", captured.getCustomerId());
        assertEquals("$100.00", captured.getLoadAmount());
    }
}