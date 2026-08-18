package com.smartbudget.service;

import com.smartbudget.dto.BudgetRequest;
import com.smartbudget.dto.BudgetStatusResponse;
import com.smartbudget.model.Budget;
import com.smartbudget.model.Category;
import com.smartbudget.model.TransactionType;
import com.smartbudget.repository.BudgetRepository;
import com.smartbudget.repository.TransactionRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository
    ) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository =
                transactionRepository;
    }

    public Budget save(
            BudgetRequest request
    ) {

        Budget budget = budgetRepository
                .findByCategoryAndMonthAndYear(
                        request.category(),
                        request.month(),
                        request.year()
                )
                .orElseGet(
                        () -> new Budget(
                                request.category(),
                                request.limitAmount(),
                                request.month(),
                                request.year()
                        )
                );

        budget.updateLimitAmount(
                request.limitAmount()
        );

        return budgetRepository.save(budget);
    }

    public List<Budget> findAll() {
        return budgetRepository.findAll();
    }

    public BudgetStatusResponse getStatus(
            Category category,
            Integer month,
            Integer year
    ) {

        Budget budget = budgetRepository
                .findByCategoryAndMonthAndYear(
                        category,
                        month,
                        year
                )
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Orcamento nao encontrado"
                        )
                );

        YearMonth yearMonth =
                YearMonth.of(year, month);

        LocalDateTime start =
                yearMonth
                        .atDay(1)
                        .atStartOfDay();

        LocalDateTime end =
                yearMonth
                        .atEndOfMonth()
                        .atTime(
                                23,
                                59,
                                59,
                                999999999
                        );

        BigDecimal spent =
                transactionRepository
                        .findByTypeAndCategoryAndCreatedAtBetween(
                                TransactionType.EXPENSE,
                                category,
                                start,
                                end
                        )
                        .stream()
                        .map(
                                transaction ->
                                        transaction.getAmount()
                        )
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal remaining =
                budget.getLimitAmount()
                        .subtract(spent);

        return new BudgetStatusResponse(
                category,
                month,
                year,
                budget.getLimitAmount(),
                spent,
                remaining
        );
    }
}