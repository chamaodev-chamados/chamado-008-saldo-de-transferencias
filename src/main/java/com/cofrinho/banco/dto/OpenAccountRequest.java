package com.cofrinho.banco.dto;

import java.math.BigDecimal;

public record OpenAccountRequest(String holderName, BigDecimal initialDeposit, BigDecimal dailyTransferLimit) {
}
