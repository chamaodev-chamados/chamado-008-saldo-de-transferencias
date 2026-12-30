package com.cofrinho.banco.repository;

import com.cofrinho.banco.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query("""
            select coalesce(sum(t.amount), 0)
            from Transfer t
            where t.sourceAccount.id = :accountId
              and t.createdAt >= :start
              and t.createdAt < :end
            """)
    BigDecimal sumSentBetween(@Param("accountId") Long accountId,
                              @Param("start") Instant start,
                              @Param("end") Instant end);
}
