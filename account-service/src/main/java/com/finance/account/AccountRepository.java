package com.finance.account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    Optional<Account> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByOwnerIdAndNameIgnoreCase(UUID ownerId, String name);

    List<Account> findAllByTypeAndOwnerId(AccountType type, UUID ownerId);
}
