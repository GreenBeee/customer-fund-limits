package com.example.fundloadprocessor.service;

import com.example.fundloadmodel.FundLoadRequest;
import com.example.fundloadprocessor.entity.LoadTransactionEntity;
import com.example.fundloadprocessor.exception.FundLoadException;
import com.example.fundloadprocessor.exception.InvalidAmountFormatException;
import com.example.fundloadprocessor.repository.LoadTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundLoadService {

    private final LoadTransactionRepository repository;
    private static final BigDecimal DAILY_LIMIT = new BigDecimal("5000.00");
    private static final BigDecimal WEEKLY_LIMIT = new BigDecimal("20000.00");
    private static final int DAILY_MAX_COUNT = 3;
    private static final ZoneId UTC = ZoneOffset.UTC;

    private BigDecimal parseAmount(String s) {
        try {
            String cleaned = s.replaceAll("[$,]", "");
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            log.error("Failed to parse amount: {}", s, e);
            throw new InvalidAmountFormatException(s, e);
        }
    }

    private ZonedDateTime startOfDay(ZonedDateTime zonedDateTime) {
        return zonedDateTime.toLocalDate().atStartOfDay(UTC);
    }

    private ZonedDateTime startOfNextDay(ZonedDateTime zonedDateTime) {
        return zonedDateTime.toLocalDate().plusDays(1).atStartOfDay(UTC);
    }

    private ZonedDateTime startOfWeek(ZonedDateTime zonedDateTime) {
        return zonedDateTime.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay(UTC);
    }

    private ZonedDateTime startOfNextWeek(ZonedDateTime zonedDateTime) {
        return zonedDateTime.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(1).atStartOfDay(UTC);
    }

    @Transactional
    public Optional<Boolean> process(FundLoadRequest fundLoadRequest) {
        log.debug("Processing fund load request - ID: {}, Customer: {}, Amount: {}",
                fundLoadRequest.getId(),
                fundLoadRequest.getCustomerId(),
                fundLoadRequest.getLoadAmount());
        try {
            var existing = repository.findByIdAndCustomerId(fundLoadRequest.getId(), fundLoadRequest.getCustomerId());
            if (existing.isPresent()) {
                log.warn("Duplicate transaction detected - ID: {}, Customer: {}",
                        fundLoadRequest.getId(), fundLoadRequest.getCustomerId());
                return Optional.empty();
            }

            var amount = parseAmount(fundLoadRequest.getLoadAmount());

            var dayStart = startOfDay(fundLoadRequest.getDateTime());
            var dayEnd = startOfNextDay(fundLoadRequest.getDateTime());

            var weekStart = startOfWeek(fundLoadRequest.getDateTime());
            var weekEnd = startOfNextWeek(fundLoadRequest.getDateTime());

            //total amount funded by a customer in 1 day
            var dayTotal = repository.sumAcceptedAmountByCustomerAndTimeBetween(
                    fundLoadRequest.getCustomerId(), dayStart, dayEnd);
            //total amount funded by a customer in 1 week
            var weekTotal = repository.sumAcceptedAmountByCustomerAndTimeBetween(
                    fundLoadRequest.getCustomerId(), weekStart, weekEnd);
            //total accepted transactions by a customer in 1 day
            long dayCount = repository.countAcceptedByCustomerAndTimeBetween(
                    fundLoadRequest.getCustomerId(), dayStart, dayEnd);

            log.debug("Customer {} limits - Daily: {}/{}, Weekly: {}/{}, Count: {}/{}",
                    fundLoadRequest.getCustomerId(),
                    dayTotal, DAILY_LIMIT,
                    weekTotal, WEEKLY_LIMIT,
                    dayCount, DAILY_MAX_COUNT);

            boolean accepted = true;
            String rejectionReason = null;

            //filling up rejection reason for logging
            if (dayTotal.add(amount).compareTo(DAILY_LIMIT) > 0) {
                accepted = false;
                rejectionReason = String.format("Daily limit exceeded: %s + %s > %s",
                        dayTotal, amount, DAILY_LIMIT);
            } else if (weekTotal.add(amount).compareTo(WEEKLY_LIMIT) > 0) {
                accepted = false;
                rejectionReason = String.format("Weekly limit exceeded: %s + %s > %s",
                        weekTotal, amount, WEEKLY_LIMIT);
            } else if (dayCount + 1 > DAILY_MAX_COUNT) {
                accepted = false;
                rejectionReason = String.format("Daily transaction count exceeded: %d >= %d",
                        dayCount + 1, DAILY_MAX_COUNT);
            }

            if (!accepted) {
                log.info("Transaction rejected - ID: {}, Customer: {}, Reason: {}",
                        fundLoadRequest.getId(),
                        fundLoadRequest.getCustomerId(),
                        rejectionReason);
            } else {
                log.info("Transaction accepted - ID: {}, Customer: {}, Amount: {}",
                        fundLoadRequest.getId(),
                        fundLoadRequest.getCustomerId(),
                        amount);
            }

            //saving transaction record
            var rec = new LoadTransactionEntity(
                    fundLoadRequest.getId(),
                    fundLoadRequest.getCustomerId(),
                    amount,
                    fundLoadRequest.getDateTime(),
                    accepted);
            repository.save(rec);

            return Optional.of(accepted);
        } catch (InvalidAmountFormatException e) {
            log.error("Invalid amount format in request - ID: {}, Amount: {}",
                    fundLoadRequest.getId(), fundLoadRequest.getLoadAmount(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error processing fund load - ID: {}, Customer: {}",
                    fundLoadRequest.getId(), fundLoadRequest.getCustomerId(), e);
            throw new FundLoadException("Failed to process fund load request", e);
        }
    }
}
