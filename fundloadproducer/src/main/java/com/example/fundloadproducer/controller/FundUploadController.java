package com.example.fundloadproducer.controller;

import com.example.fundloadproducer.model.FileProcessingResult;
import com.example.fundloadproducer.model.FileUploadResponse;
import com.example.fundloadproducer.service.FundLoadProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/v1/fundupload")
@RequiredArgsConstructor
public class FundUploadController {

    private final FundLoadProcessorService processor;

    @PostMapping
    public ResponseEntity<FileUploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        log.info("Received file upload request - Filename: {}, Size: {} bytes",
                file.getOriginalFilename(), file.getSize());

        if (file.isEmpty()) {
            log.warn("Empty file uploaded");
            return ResponseEntity.badRequest()
                    .body(new FileUploadResponse(false, "File is empty", null));
        }

        try {
            FileProcessingResult result = processor.processFile(file.getInputStream());

            String message = String.format(
                    "File processed. Total: %d, Success: %d, Failed: %d (%.1f%% success rate)",
                    result.totalLines(),
                    result.successCount(),
                    result.failureCount(),
                    result.getSuccessRate());

            return ResponseEntity.ok(new FileUploadResponse(true, message, result));

        } catch (IOException e) {
            log.error("IO error processing file: {}", file.getOriginalFilename(), e);
            return ResponseEntity.status(500)
                    .body(new FileUploadResponse(false, "IO error: " + e.getMessage(), null));
        } catch (Exception e) {
            log.error("Unexpected error processing file: {}", file.getOriginalFilename(), e);
            return ResponseEntity.status(500)
                    .body(new FileUploadResponse(false, "Unexpected error: " + e.getMessage(), null));
        }
    }

    @GetMapping("/input")
    public ResponseEntity<FileUploadResponse> getOutputBasedOnPredefinedInput() {
        log.info("Processing predefined input file");

        try (var is = new ClassPathResource("input.txt").getInputStream()) {
            FileProcessingResult result = processor.processFile(is);

            String message = String.format(
                    "Predefined file processed. Total: %d, Success: %d, Failed: %d",
                    result.totalLines(),
                    result.successCount(),
                    result.failureCount());

            return ResponseEntity.ok(new FileUploadResponse(true, message, result));

        } catch (IOException e) {
            log.error("Error reading predefined input file", e);
            return ResponseEntity.status(500)
                    .body(new FileUploadResponse(false, "Failed to read input file: " + e.getMessage(), null));
        } catch (Exception e) {
            log.error("Unexpected error processing predefined input", e);
            return ResponseEntity.status(500)
                    .body(new FileUploadResponse(false, "Unexpected error: " + e.getMessage(), null));
        }
    }
}

