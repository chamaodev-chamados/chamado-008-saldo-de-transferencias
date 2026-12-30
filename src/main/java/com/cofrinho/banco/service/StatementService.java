package com.cofrinho.banco.service;

import com.cofrinho.banco.entity.Account;
import com.cofrinho.banco.entity.EntryType;
import com.cofrinho.banco.entity.StatementEntry;
import com.cofrinho.banco.repository.StatementEntryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

@Service
public class StatementService {

    private final StatementEntryRepository statementEntryRepository;
    private final Clock clock;

    public StatementService(StatementEntryRepository statementEntryRepository, Clock clock) {
        this.statementEntryRepository = statementEntryRepository;
        this.clock = clock;
    }

    public void register(Account account, EntryType type, BigDecimal amount) {
        statementEntryRepository.save(
                new StatementEntry(account, type, amount, account.getBalance(), clock.instant()));
    }

    public List<StatementEntry> findByAccount(Long accountId) {
        return statementEntryRepository.findByAccountIdOrderByIdAsc(accountId);
    }
}
