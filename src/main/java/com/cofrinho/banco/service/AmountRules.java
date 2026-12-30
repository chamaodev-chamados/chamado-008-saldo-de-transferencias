package com.cofrinho.banco.service;

import com.cofrinho.banco.exception.BusinessRuleException;

import java.math.BigDecimal;

final class AmountRules {

    private AmountRules() {
    }

    static BigDecimal requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BusinessRuleException("O valor deve ser maior que zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new BusinessRuleException("O valor deve ter no máximo duas casas decimais.");
        }
        return amount.setScale(2);
    }
}
