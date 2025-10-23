package com.example.fundloadprocessor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafkaStreams;

@SpringBootApplication
@EnableKafkaStreams
public class FundLoadProcessorApplication {

    public static void main(String[] args) {
        SpringApplication.run(FundLoadProcessorApplication.class, args);
    }

}
