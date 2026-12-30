package com.cofrinho.banco.repository;

import com.cofrinho.banco.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
