package com.example.fundloadprocessor.service;

import com.example.fundloadmodel.FundLoadRequest;
import com.example.fundloadprocessor.entity.LoadTransactionEntity;
import com.example.fundloadprocessor.repository.LoadTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FundLoadServiceTest {

    @Mock
    private LoadTransactionRepository repository;

    @InjectMocks
    private FundLoadService service;

    @Test
    void testProcess_AcceptsWithinLimits() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$1000.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(repository.findByIdAndCustomerId("1", "100")).thenReturn(Optional.empty());
        when(repository.sumAcceptedAmountByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        when(repository.countAcceptedByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(0L);

        Optional<Boolean> result = service.process(request);

        assertTrue(result.isPresent());
        assertTrue(result.get());
        verify(repository).save(any(LoadTransactionEntity.class));
    }

    @Test
    void testProcess_RejectsDailyLimit() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$3000.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(repository.findByIdAndCustomerId("1", "100")).thenReturn(Optional.empty());
        when(repository.sumAcceptedAmountByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(new BigDecimal("3000.00"));
        when(repository.countAcceptedByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(0L);

        Optional<Boolean> result = service.process(request);

        assertTrue(result.isPresent());
        assertFalse(result.get());
    }

    @Test
    void testProcess_RejectsWeeklyLimit() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$5000.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(repository.findByIdAndCustomerId("1", "100")).thenReturn(Optional.empty());
        when(repository.sumAcceptedAmountByCustomerAndTimeBetween(eq("100"), any(), any()))
                .thenReturn(BigDecimal.ZERO)
                .thenReturn(new BigDecimal("16000.00"));
        when(repository.countAcceptedByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(0L);

        Optional<Boolean> result = service.process(request);

        assertTrue(result.isPresent());
        assertFalse(result.get());
    }

    @Test
    void testProcess_RejectsDailyCountLimit() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$100.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        when(repository.findByIdAndCustomerId("1", "100")).thenReturn(Optional.empty());
        when(repository.sumAcceptedAmountByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        when(repository.countAcceptedByCustomerAndTimeBetween(any(), any(), any()))
                .thenReturn(3L);

        Optional<Boolean> result = service.process(request);

        assertTrue(result.isPresent());
        assertFalse(result.get());
    }

    @Test
    void testProcess_IgnoresDuplicate() {
        FundLoadRequest request = new FundLoadRequest(
                "1", "100", "$100.00", ZonedDateTime.parse("2000-01-01T00:00:00Z")
        );

        LoadTransactionEntity existing = new LoadTransactionEntity(
                "1", "100", new BigDecimal("100.00"),
                ZonedDateTime.parse("2000-01-01T00:00:00Z"), true
        );

        when(repository.findByIdAndCustomerId("1", "100")).thenReturn(Optional.of(existing));

        Optional<Boolean> result = service.process(request);

        assertFalse(result.isPresent());
        verify(repository, never()).save(any());
    }
}