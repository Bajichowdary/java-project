package com.finance.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class TransactionDtos {
    private TransactionDtos() {
    }

    public record TransactionRequest(
            @NotNull UUID accountId,
            @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
            @NotNull TransactionType type,
            @NotBlank @Size(max = 80) String category,
            @Size(max = 500) String description,
            @NotNull LocalDate transactionDate) {
    }

    public record TransactionResponse(
            UUID id,
            UUID accountId,
            BigDecimal amount,
            TransactionType type,
            String category,
            String description,
            LocalDate transactionDate,
            Instant createdAt) {
        static TransactionResponse from(FinancialTransaction transaction) {
            return new TransactionResponse(transaction.getId(), transaction.getAccountId(),
                    transaction.getAmount(), transaction.getType(), transaction.getCategory(),
                    transaction.getDescription(), transaction.getTransactionDate(), transaction.getCreatedAt());
        }
    }

    public record SpendingReport(
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal income,
            BigDecimal expenses,
            BigDecimal netCashFlow,
            Map<String, BigDecimal> expensesByCategory) {
    }
}
