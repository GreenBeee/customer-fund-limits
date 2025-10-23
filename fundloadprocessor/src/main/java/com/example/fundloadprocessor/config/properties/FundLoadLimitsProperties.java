package com.example.fundloadprocessor.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@ConfigurationProperties(prefix = "fund-load.limits")
@Data
public class FundLoadLimitsProperties {
    private BigDecimal dailyAmount = new BigDecimal("5000.00");
    private BigDecimal weeklyAmount = new BigDecimal("20000.00");
    private int dailyCount = 3;
}
