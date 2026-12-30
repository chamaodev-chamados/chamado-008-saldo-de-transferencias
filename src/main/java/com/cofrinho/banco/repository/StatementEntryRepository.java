package com.cofrinho.banco.repository;

import com.cofrinho.banco.entity.StatementEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatementEntryRepository extends JpaRepository<StatementEntry, Long> {

    List<StatementEntry> findByAccountIdOrderByIdAsc(Long accountId);
}
