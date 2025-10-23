package com.example.fundloadproducer.controller;

import com.example.fundloadproducer.model.FileProcessingResult;
import com.example.fundloadproducer.service.FundLoadProcessorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FundUploadController.class)
public class FundUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FundLoadProcessorService processorService;

    @Test
    void testUploadFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        FileProcessingResult result = new FileProcessingResult(10, 9, 1);
        when(processorService.processFile(any())).thenReturn(result);

        mockMvc.perform(multipart("/v1/fundupload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.details.totalLines").value(10))
                .andExpect(jsonPath("$.details.successCount").value(9))
                .andExpect(jsonPath("$.details.failureCount").value(1));
    }

    @Test
    void testUploadFile_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                new byte[0]
        );

        mockMvc.perform(multipart("/v1/fundupload").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("File is empty"));
    }

    @Test
    void testUploadFile_IOException() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        when(processorService.processFile(any())).thenThrow(new IOException("IO Error"));

        mockMvc.perform(multipart("/v1/fundupload").file(file))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("IO error")));
    }
}