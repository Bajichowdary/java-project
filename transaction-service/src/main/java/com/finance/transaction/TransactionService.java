package com.finance.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {
    private final TransactionRepository transactions;

    public TransactionService(TransactionRepository transactions) {
        this.transactions = transactions;
    }

    @Transactional
    public TransactionDtos.TransactionResponse create(UUID ownerId, TransactionDtos.TransactionRequest request) {
        FinancialTransaction transaction = new FinancialTransaction(
                ownerId,
                request.accountId(),
                request.amount(),
                request.type(),
                request.category().trim(),
                request.description(),
                request.transactionDate());
        return TransactionDtos.TransactionResponse.from(transactions.save(transaction));
    }

    @Transactional(readOnly = true)
    public List<TransactionDtos.TransactionResponse> findAll(UUID ownerId) {
        return transactions.findAllByOwnerIdOrderByTransactionDateDesc(ownerId).stream()
                .map(TransactionDtos.TransactionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionDtos.TransactionResponse> findByAccount(UUID ownerId, UUID accountId) {
        return transactions.findAllByOwnerIdAndAccountIdOrderByTransactionDateDesc(ownerId, accountId).stream()
                .map(TransactionDtos.TransactionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionDtos.TransactionResponse> findByDateRange(UUID ownerId, LocalDate start, LocalDate end) {
        validateDateRange(start, end);
        return transactions.findAllByOwnerIdAndTransactionDateBetweenOrderByTransactionDateDesc(ownerId, start, end)
                .stream().map(TransactionDtos.TransactionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TransactionDtos.SpendingReport report(UUID ownerId, LocalDate start, LocalDate end) {
        List<FinancialTransaction> result = transactions
                .findAllByOwnerIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                        ownerId, validateDateRange(start, end), end);

        BigDecimal income = result.stream()
                .filter(item -> item.getType() == TransactionType.INCOME)
                .map(FinancialTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expenses = result.stream()
                .filter(item -> item.getType() == TransactionType.EXPENSE)
                .map(FinancialTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> categories = result.stream()
                .filter(item -> item.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        FinancialTransaction::getCategory,
                        Collectors.mapping(FinancialTransaction::getAmount,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        Map<String, BigDecimal> sortedCategories = categories.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (first, second) -> first, LinkedHashMap::new));
        return new TransactionDtos.SpendingReport(start, end, income, expenses,
                income.subtract(expenses), sortedCategories);
    }

    @Transactional
    public void delete(UUID ownerId, UUID id) {
        FinancialTransaction transaction = transactions.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        transactions.delete(transaction);
    }

    private LocalDate validateDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "end must be on or after start");
        }
        return start;
    }
}
