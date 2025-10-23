package com.example.fundloadconsumer.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v1/output")
public class OutputController {

    @Value("${fund-load.output.file.path:output.txt}")
    private String outputFilePath;

    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getOutputContent() {
        try {
            Path path = Paths.get(outputFilePath);

            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            String content = Files.readString(path);
            return ResponseEntity.ok(content);

        } catch (IOException e) {
            log.error("Error reading output file", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/lines")
    public ResponseEntity<List<String>> getOutputLines() {
        try {
            Path path = Paths.get(outputFilePath);

            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            List<String> lines = Files.readAllLines(path);
            return ResponseEntity.ok(lines);

        } catch (IOException e) {
            log.error("Error reading output file", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadOutput() {
        try {
            Path path = Paths.get(outputFilePath);

            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(path);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"output.txt\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);

        } catch (Exception e) {
            log.error("Error downloading output file", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping
    public ResponseEntity<String> clearOutput() {
        try {
            Path path = Paths.get(outputFilePath);

            if (Files.exists(path)) {
                Files.delete(path);
                log.info("Output file deleted: {}", outputFilePath);
                return ResponseEntity.ok("Output file cleared");
            }

            return ResponseEntity.ok("Output file does not exist");

        } catch (IOException e) {
            log.error("Error deleting output file", e);
            return ResponseEntity.internalServerError()
                    .body("Failed to clear output file");
        }
    }
}