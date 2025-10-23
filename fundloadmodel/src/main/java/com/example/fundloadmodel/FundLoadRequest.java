package com.example.fundloadmodel;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FundLoadRequest {

    @JsonProperty("id")
    private String id;

    @JsonProperty("customer_id")
    private String customerId;

    @JsonProperty("load_amount")
    private String loadAmount;

    @JsonProperty("time")
    private ZonedDateTime dateTime;

    public BigDecimal getAmount() {
        return new BigDecimal(loadAmount.replace("$", ""));
    }

}
