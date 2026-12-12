package com.finance.transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<FinancialTransaction, UUID> {
    List<FinancialTransaction> findAllByOwnerIdOrderByTransactionDateDesc(UUID ownerId);

    List<FinancialTransaction> findAllByOwnerIdAndAccountIdOrderByTransactionDateDesc(UUID ownerId, UUID accountId);

    List<FinancialTransaction> findAllByOwnerIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            UUID ownerId, LocalDate start, LocalDate end);

    Optional<FinancialTransaction> findByIdAndOwnerId(UUID id, UUID ownerId);
}
