package com.example.fundloadprocessor.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.TimeZoneStorage;
import org.hibernate.annotations.TimeZoneStorageType;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Entity
@Table(name = "load_transactions",
        indexes = {
                @Index(name = "idx_customer_time", columnList = "customerId,eventTime"),
                @Index(name = "idx_customer_accepted", columnList = "customerId,accepted")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoadTransactionEntity {
    @Id
    private String id; // same as event id; used for duplicate detection

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @TimeZoneStorage(TimeZoneStorageType.COLUMN)
    @Column(name = "event_time", nullable = false)
    private ZonedDateTime eventTime;

    @Column(name = "accepted", nullable = false)
    private boolean accepted;

}
