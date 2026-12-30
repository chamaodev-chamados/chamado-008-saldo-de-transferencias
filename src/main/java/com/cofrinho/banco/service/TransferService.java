package com.cofrinho.banco.service;

import com.cofrinho.banco.entity.Account;
import com.cofrinho.banco.entity.EntryType;
import com.cofrinho.banco.entity.Transfer;
import com.cofrinho.banco.exception.BusinessRuleException;
import com.cofrinho.banco.exception.ResourceNotFoundException;
import com.cofrinho.banco.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;

@Service
public class TransferService {

    private final AccountService accountService;
    private final DailyLimitService dailyLimitService;
    private final StatementService statementService;
    private final TransferRepository transferRepository;
    private final Clock clock;

    public TransferService(AccountService accountService, DailyLimitService dailyLimitService,
                           StatementService statementService, TransferRepository transferRepository, Clock clock) {
        this.accountService = accountService;
        this.dailyLimitService = dailyLimitService;
        this.statementService = statementService;
        this.transferRepository = transferRepository;
        this.clock = clock;
    }

    @Transactional
    public Transfer transfer(Long sourceAccountId, Long targetAccountId, BigDecimal value) {
        BigDecimal amount = AmountRules.requirePositive(value);
        if (sourceAccountId == null || targetAccountId == null) {
            throw new BusinessRuleException("Informe as contas de origem e destino.");
        }
        if (sourceAccountId.equals(targetAccountId)) {
            throw new BusinessRuleException("A conta de destino deve ser diferente da conta de origem.");
        }

        Account source = accountService.findById(sourceAccountId);
        Account target = accountService.findById(targetAccountId);

        if (!source.canCover(amount)) {
            throw new BusinessRuleException("Saldo insuficiente.");
        }
        dailyLimitService.check(source, amount);

        Transfer transfer = transferRepository.save(new Transfer(source, target, amount, clock.instant()));

        source.debit(amount);
        target.credit(amount);
        statementService.register(source, EntryType.TRANSFER_OUT, amount);
        statementService.register(target, EntryType.TRANSFER_IN, amount);

        return transfer;
    }

    @Transactional(readOnly = true)
    public Transfer findById(Long transferId) {
        return transferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transferência não encontrada."));
    }
}
