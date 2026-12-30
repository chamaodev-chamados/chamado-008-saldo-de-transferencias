package com.cofrinho.banco.service;

import com.cofrinho.banco.entity.Account;
import com.cofrinho.banco.entity.EntryType;
import com.cofrinho.banco.entity.StatementEntry;
import com.cofrinho.banco.exception.BusinessRuleException;
import com.cofrinho.banco.exception.ResourceNotFoundException;
import com.cofrinho.banco.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

@Service
public class AccountService {

    private static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("5000.00");

    private final AccountRepository accountRepository;
    private final StatementService statementService;
    private final Clock clock;

    public AccountService(AccountRepository accountRepository, StatementService statementService, Clock clock) {
        this.accountRepository = accountRepository;
        this.statementService = statementService;
        this.clock = clock;
    }

    @Transactional
    public Account open(String holderName, BigDecimal initialDeposit, BigDecimal dailyTransferLimit) {
        if (holderName == null || holderName.isBlank()) {
            throw new BusinessRuleException("Informe o nome do titular.");
        }
        BigDecimal limit = dailyTransferLimit == null
                ? DEFAULT_DAILY_LIMIT
                : AmountRules.requirePositive(dailyTransferLimit);

        Account account = accountRepository.save(new Account(holderName, limit, clock.instant()));
        if (initialDeposit != null && initialDeposit.signum() != 0) {
            BigDecimal amount = AmountRules.requirePositive(initialDeposit);
            account.credit(amount);
            statementService.register(account, EntryType.DEPOSIT, amount);
        }
        return account;
    }

    @Transactional
    public Account deposit(Long accountId, BigDecimal value) {
        BigDecimal amount = AmountRules.requirePositive(value);
        Account account = findById(accountId);

        account.credit(amount);
        statementService.register(account, EntryType.DEPOSIT, amount);
        return account;
    }

    @Transactional(readOnly = true)
    public Account findById(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Conta não encontrada."));
    }

    @Transactional(readOnly = true)
    public List<StatementEntry> statement(Long accountId) {
        findById(accountId);
        return statementService.findByAccount(accountId);
    }
}
