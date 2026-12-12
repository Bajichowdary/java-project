package com.finance.account;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional
    public AccountDtos.AccountResponse create(UUID ownerId, AccountDtos.AccountRequest request) {
        if (accounts.existsByOwnerIdAndNameIgnoreCase(ownerId, request.name().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this name already exists");
        }
        BigDecimal balance = request.initialBalance() == null ? BigDecimal.ZERO : request.initialBalance();
        Account account = new Account(ownerId, request.name().trim(), request.type(), balance, request.currency());
        return AccountDtos.AccountResponse.from(accounts.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountDtos.AccountResponse> findAll(UUID ownerId) {
        return accounts.findAllByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(AccountDtos.AccountResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountDtos.AccountResponse findById(UUID ownerId, UUID id) {
        return AccountDtos.AccountResponse.from(findOwnedAccount(ownerId, id));
    }

    @Transactional
    public AccountDtos.AccountResponse update(UUID ownerId, UUID id, AccountDtos.AccountRequest request) {
        Account account = findOwnedAccount(ownerId, id);
        account.update(request.name().trim(), request.type(), request.currency());
        return AccountDtos.AccountResponse.from(accounts.save(account));
    }

    @Transactional
    public void delete(UUID ownerId, UUID id) {
        accounts.delete(findOwnedAccount(ownerId, id));
    }

    @Transactional(readOnly = true)
    public AccountDtos.AccountSummary summary(UUID ownerId) {
        List<Account> owned = accounts.findAllByOwnerIdOrderByCreatedAtDesc(ownerId);
        Map<String, BigDecimal> balancesByCurrency = owned.stream()
                .collect(Collectors.toMap(Account::getCurrency, Account::getBalance, BigDecimal::add, TreeMap::new));
        return new AccountDtos.AccountSummary(owned.size(), balancesByCurrency);
    }

    private Account findOwnedAccount(UUID ownerId, UUID id) {
        return accounts.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }
}
