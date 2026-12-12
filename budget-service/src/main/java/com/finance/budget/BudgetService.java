package com.finance.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BudgetService {
    private final BudgetRepository budgets;

    public BudgetService(BudgetRepository budgets) {
        this.budgets = budgets;
    }

    @Transactional
    public BudgetDtos.BudgetResponse create(UUID ownerId, BudgetDtos.BudgetRequest request) {
        validateDates(request.startDate(), request.endDate());
        Budget budget = new Budget(ownerId, request.category().trim(), request.limitAmount(),
                request.startDate(), request.endDate(), request.period());
        return BudgetDtos.BudgetResponse.from(budgets.save(budget));
    }

    @Transactional(readOnly = true)
    public List<BudgetDtos.BudgetResponse> findAll(UUID ownerId) {
        return budgets.findAllByOwnerIdOrderByStartDateDesc(ownerId).stream()
                .map(BudgetDtos.BudgetResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BudgetDtos.BudgetResponse findById(UUID ownerId, UUID id) {
        return BudgetDtos.BudgetResponse.from(findOwnedBudget(ownerId, id));
    }

    @Transactional
    public BudgetDtos.BudgetResponse update(UUID ownerId, UUID id, BudgetDtos.BudgetRequest request) {
        validateDates(request.startDate(), request.endDate());
        Budget budget = findOwnedBudget(ownerId, id);
        budget.update(request.category().trim(), request.limitAmount(),
                request.startDate(), request.endDate(), request.period());
        return BudgetDtos.BudgetResponse.from(budgets.save(budget));
    }

    @Transactional
    public BudgetDtos.BudgetResponse addSpending(UUID ownerId, UUID id, BigDecimal amount) {
        Budget budget = findOwnedBudget(ownerId, id);
        budget.addSpending(amount);
        return BudgetDtos.BudgetResponse.from(budgets.save(budget));
    }

    @Transactional(readOnly = true)
    public List<BudgetDtos.BudgetResponse> findActive(UUID ownerId, LocalDate date) {
        return budgets.findAllByOwnerIdOrderByStartDateDesc(ownerId).stream()
                .filter(budget -> !date.isBefore(budget.getStartDate()) && !date.isAfter(budget.getEndDate()))
                .map(BudgetDtos.BudgetResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BudgetDtos.BudgetResponse> findOverBudget(UUID ownerId) {
        return budgets.findAllByOwnerIdOrderByStartDateDesc(ownerId).stream()
                .filter(budget -> budget.getSpentAmount().compareTo(budget.getLimitAmount()) > 0)
                .map(BudgetDtos.BudgetResponse::from)
                .toList();
    }

    @Transactional
    public void delete(UUID ownerId, UUID id) {
        budgets.delete(findOwnedBudget(ownerId, id));
    }

    private Budget findOwnedBudget(UUID ownerId, UUID id) {
        return budgets.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endDate must be on or after startDate");
        }
    }
}
