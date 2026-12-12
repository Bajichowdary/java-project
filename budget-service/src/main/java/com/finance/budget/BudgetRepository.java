package com.finance.budget;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {
    List<Budget> findAllByOwnerIdOrderByStartDateDesc(UUID ownerId);

    Optional<Budget> findByIdAndOwnerId(UUID id, UUID ownerId);
}
