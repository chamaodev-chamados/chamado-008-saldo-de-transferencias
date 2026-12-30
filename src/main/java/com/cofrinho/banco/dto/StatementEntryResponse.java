package com.cofrinho.banco.dto;

import com.cofrinho.banco.entity.EntryType;
import com.cofrinho.banco.entity.StatementEntry;

import java.math.BigDecimal;
import java.time.Instant;

public record StatementEntryResponse(Long id, EntryType type, BigDecimal amount, BigDecimal balanceAfter,
                                     Instant createdAt) {

    public static StatementEntryResponse from(StatementEntry entry) {
        return new StatementEntryResponse(entry.getId(), entry.getType(), entry.getAmount(),
                entry.getBalanceAfter(), entry.getCreatedAt());
    }
}
