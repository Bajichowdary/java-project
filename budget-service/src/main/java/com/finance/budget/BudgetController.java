package com.finance.budget;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {
    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetDtos.BudgetResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody BudgetDtos.BudgetRequest request) {
        return budgetService.create(ownerId(jwt), request);
    }

    @GetMapping
    public List<BudgetDtos.BudgetResponse> findAll(@AuthenticationPrincipal Jwt jwt) {
        return budgetService.findAll(ownerId(jwt));
    }

    @GetMapping("/active")
    public List<BudgetDtos.BudgetResponse> findActive(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return budgetService.findActive(ownerId(jwt), date == null ? LocalDate.now() : date);
    }

    @GetMapping("/alerts")
    public List<BudgetDtos.BudgetResponse> findOverBudget(@AuthenticationPrincipal Jwt jwt) {
        return budgetService.findOverBudget(ownerId(jwt));
    }

    @GetMapping("/{id}")
    public BudgetDtos.BudgetResponse findById(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return budgetService.findById(ownerId(jwt), id);
    }

    @PutMapping("/{id}")
    public BudgetDtos.BudgetResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody BudgetDtos.BudgetRequest request) {
        return budgetService.update(ownerId(jwt), id, request);
    }

    @PostMapping("/{id}/spending")
    public BudgetDtos.BudgetResponse addSpending(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody BudgetDtos.SpendingRequest request) {
        return budgetService.addSpending(ownerId(jwt), id, request.amount());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        budgetService.delete(ownerId(jwt), id);
    }

    private UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
