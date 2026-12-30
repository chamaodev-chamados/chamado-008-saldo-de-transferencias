package com.cofrinho.banco.service;

import com.cofrinho.banco.entity.Account;
import com.cofrinho.banco.exception.BusinessRuleException;
import com.cofrinho.banco.repository.TransferRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

@Service
public class DailyLimitService {

    private final TransferRepository transferRepository;
    private final Clock clock;

    public DailyLimitService(TransferRepository transferRepository, Clock clock) {
        this.transferRepository = transferRepository;
        this.clock = clock;
    }

    public void check(Account source, BigDecimal amount) {
        LocalDate today = LocalDate.now(clock);
        Instant start = today.atStartOfDay(clock.getZone()).toInstant();
        Instant end = today.plusDays(1).atStartOfDay(clock.getZone()).toInstant();

        BigDecimal sentToday = transferRepository.sumSentBetween(source.getId(), start, end);
        if (sentToday.add(amount).compareTo(source.getDailyTransferLimit()) > 0) {
            throw new BusinessRuleException("Limite diário de transferências excedido.");
        }
    }
}
