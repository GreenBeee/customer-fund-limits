package com.example.fundloadproducer.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@EmbeddedKafka(
        partitions = 1,
        topics = {"fund-load-requests", "fund-load-responses"},
        brokerProperties = {"listeners=PLAINTEXT://localhost:9093", "port=9093"}
)
public class FundUploadIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testEndToEndFileUpload() throws Exception {
        String content = """
            {"id":"1","customer_id":"100","load_amount":"$100.00","time":"2000-01-01T00:00:00Z"}
            {"id":"2","customer_id":"100","load_amount":"$200.00","time":"2000-01-01T01:00:00Z"}
            """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/v1/fundupload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.details.totalLines").value(2))
                .andExpect(jsonPath("$.details.successCount").value(2));
    }
}