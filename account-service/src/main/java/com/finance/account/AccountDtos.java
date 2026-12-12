package com.finance.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AccountDtos {
    private AccountDtos() {
    }

    public record AccountRequest(
            @NotBlank @Size(max = 100) String name,
            @NotNull AccountType type,
            @DecimalMin("0.00") BigDecimal initialBalance,
            @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency) {
    }

    public record AccountResponse(
            UUID id,
            String name,
            AccountType type,
            BigDecimal balance,
            String currency,
            Instant createdAt,
            Instant updatedAt) {
        static AccountResponse from(Account account) {
            return new AccountResponse(account.getId(), account.getName(), account.getType(),
                    account.getBalance(), account.getCurrency(), account.getCreatedAt(), account.getUpdatedAt());
        }
    }

    public record AccountSummary(long accountCount, Map<String, BigDecimal> balancesByCurrency) {
    }
}
