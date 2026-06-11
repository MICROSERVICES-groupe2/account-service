package com.bankplatform.accounts.repository;

import com.bankplatform.accounts.model.BalanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BalanceHistoryRepository extends JpaRepository<BalanceHistory, UUID> {
    List<BalanceHistory> findByAccountIdOrderByDateAsc(UUID accountId);
    Optional<BalanceHistory> findByAccountIdAndDate(UUID accountId, LocalDate date);
}
