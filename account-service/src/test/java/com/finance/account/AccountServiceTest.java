package com.finance.account;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AccountServiceTest {
    private AccountRepository accounts;
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accounts = mock(AccountRepository.class);
        accountService = new AccountService(accounts);
    }

    @Test
    void accountLookupAlwaysIncludesAuthenticatedOwner() {
        UUID ownerId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        when(accounts.findByIdAndOwnerId(accountId, ownerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.findById(ownerId, accountId))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(error -> org.assertj.core.api.Assertions.assertThat(
                        ((ResponseStatusException) error).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verify(accounts).findByIdAndOwnerId(accountId, ownerId);
    }

    @Test
    void summaryDoesNotAddBalancesAcrossDifferentCurrencies() {
        UUID ownerId = UUID.randomUUID();
        when(accounts.findAllByOwnerIdOrderByCreatedAtDesc(ownerId)).thenReturn(List.of(
                new Account(ownerId, "Checking", AccountType.CHECKING, new BigDecimal("100.00"), "USD"),
                new Account(ownerId, "Savings", AccountType.SAVINGS, new BigDecimal("50.00"), "EUR")));

        AccountDtos.AccountSummary summary = accountService.summary(ownerId);

        assertThat(summary.accountCount()).isEqualTo(2);
        assertThat(summary.balancesByCurrency()).containsEntry("USD", new BigDecimal("100.00"))
                .containsEntry("EUR", new BigDecimal("50.00"));
    }
}
