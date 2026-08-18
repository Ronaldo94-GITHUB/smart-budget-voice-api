package com.smartbudget.service;

import com.smartbudget.dto.BudgetStatusResponse;
import com.smartbudget.model.Budget;
import com.smartbudget.model.Category;
import com.smartbudget.model.Transaction;
import com.smartbudget.model.TransactionType;
import com.smartbudget.repository.BudgetRepository;
import com.smartbudget.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BudgetServiceTest {

    private BudgetRepository budgetRepository;
    private TransactionRepository transactionRepository;
    private BudgetService service;

    @BeforeEach
    void setUp() {
        budgetRepository =
                mock(BudgetRepository.class);

        transactionRepository =
                mock(TransactionRepository.class);

        service =
                new BudgetService(
                        budgetRepository,
                        transactionRepository
                );
    }

    @Test
    void shouldCalculateBudgetStatus() {
        Budget budget =
                mock(Budget.class);

        Transaction expense =
                mock(Transaction.class);

        when(
            budgetRepository
                .findByCategoryAndMonthAndYear(
                    Category.ALIMENTACAO,
                    8,
                    2026
                )
        )
        .thenReturn(Optional.of(budget));

        when(budget.getLimitAmount())
                .thenReturn(
                    new BigDecimal("1000.00")
                );

        when(expense.getAmount())
                .thenReturn(
                    new BigDecimal("250.00")
                );

        when(
            transactionRepository
                .findByTypeAndCategoryAndCreatedAtBetween(
                    eq(TransactionType.EXPENSE),
                    eq(Category.ALIMENTACAO),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)
                )
        )
        .thenReturn(List.of(expense));

        BudgetStatusResponse result =
                service.getStatus(
                        Category.ALIMENTACAO,
                        8,
                        2026
                );

        assertEquals(
                new BigDecimal("250.00"),
                result.spentAmount()
        );

        assertEquals(
                new BigDecimal("750.00"),
                result.remainingAmount()
        );
    }
}