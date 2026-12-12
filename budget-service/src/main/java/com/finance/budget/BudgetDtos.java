package com.finance.budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class BudgetDtos {
    private BudgetDtos() {
    }

    public record BudgetRequest(
            @NotBlank @Size(max = 80) String category,
            @NotNull @DecimalMin(value = "0.01") BigDecimal limitAmount,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @NotNull BudgetPeriod period) {
    }

    public record SpendingRequest(@NotNull @DecimalMin(value = "0.01") BigDecimal amount) {
    }

    public record BudgetResponse(
            UUID id,
            String category,
            BigDecimal limitAmount,
            BigDecimal spentAmount,
            BigDecimal remainingAmount,
            boolean overBudget,
            BigDecimal percentageUsed,
            LocalDate startDate,
            LocalDate endDate,
            BudgetPeriod period,
            Instant createdAt,
            Instant updatedAt) {
        static BudgetResponse from(Budget budget) {
            BigDecimal percentage = budget.getSpentAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(budget.getLimitAmount(), 2, RoundingMode.HALF_UP);
            return new BudgetResponse(
                    budget.getId(),
                    budget.getCategory(),
                    budget.getLimitAmount(),
                    budget.getSpentAmount(),
                    budget.getLimitAmount().subtract(budget.getSpentAmount()),
                    budget.getSpentAmount().compareTo(budget.getLimitAmount()) > 0,
                    percentage,
                    budget.getStartDate(),
                    budget.getEndDate(),
                    budget.getPeriod(),
                    budget.getCreatedAt(),
                    budget.getUpdatedAt());
        }
    }
}
