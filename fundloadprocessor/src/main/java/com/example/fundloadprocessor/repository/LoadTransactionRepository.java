package com.example.fundloadprocessor.repository;

import com.example.fundloadprocessor.entity.LoadTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;

public interface LoadTransactionRepository extends JpaRepository<LoadTransactionEntity, String> {

    Optional<LoadTransactionEntity> findByIdAndCustomerId(String id, String customerId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM LoadTransactionEntity t " +
            "WHERE t.customerId = :customerId " +
            "AND t.accepted = true " +
            "AND t.eventTime >= :start AND t.eventTime < :end")
    BigDecimal sumAcceptedAmountByCustomerAndTimeBetween(
            @Param("customerId") String customerId,
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end);

    @Query("SELECT COUNT(t) FROM LoadTransactionEntity t " +
            "WHERE t.customerId = :customerId " +
            "AND t.accepted = true " +
            "AND t.eventTime >= :start AND t.eventTime < :end")
    long countAcceptedByCustomerAndTimeBetween(
            @Param("customerId") String customerId,
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end);
}
