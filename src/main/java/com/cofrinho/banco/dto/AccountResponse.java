package com.cofrinho.banco.dto;

import com.cofrinho.banco.entity.Account;

import java.math.BigDecimal;

public record AccountResponse(Long id, String holderName, BigDecimal balance, BigDecimal dailyTransferLimit) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getHolderName(), account.getBalance(),
                account.getDailyTransferLimit());
    }
}
