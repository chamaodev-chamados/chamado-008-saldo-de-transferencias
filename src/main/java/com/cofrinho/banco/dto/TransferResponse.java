package com.cofrinho.banco.dto;

import com.cofrinho.banco.entity.Transfer;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(Long id, Long sourceAccountId, Long targetAccountId, BigDecimal amount,
                               Instant createdAt) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(transfer.getId(), transfer.getSourceAccount().getId(),
                transfer.getTargetAccount().getId(), transfer.getAmount(), transfer.getCreatedAt());
    }
}
