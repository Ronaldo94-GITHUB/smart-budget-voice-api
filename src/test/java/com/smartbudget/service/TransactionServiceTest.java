package com.smartbudget.service;

import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.model.Category;
import com.smartbudget.model.Transaction;
import com.smartbudget.model.TransactionType;
import com.smartbudget.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransactionServiceTest {

    private TransactionRepository repository;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        repository =
                mock(TransactionRepository.class);

        service =
                new TransactionService(repository);
    }

    @Test
    void shouldCalculateBalance() {
        Transaction income =
                mock(Transaction.class);

        Transaction expense =
                mock(Transaction.class);

        when(income.getType())
                .thenReturn(TransactionType.INCOME);

        when(income.getAmount())
                .thenReturn(new BigDecimal("3000.00"));

        when(expense.getType())
                .thenReturn(TransactionType.EXPENSE);

        when(expense.getAmount())
                .thenReturn(new BigDecimal("250.00"));

        when(repository.findAll())
                .thenReturn(
                    List.of(income, expense)
                );

        assertEquals(
                new BigDecimal("2750.00"),
                service.calculateBalance()
        );
    }

    @Test
    void shouldNotCreateImmediateDuplicateFromTool() {
        TransactionRequest request =
                new TransactionRequest(
                        "Supermercado",
                        new BigDecimal("45.00"),
                        TransactionType.EXPENSE,
                        Category.ALIMENTACAO
                );

        Transaction existing =
                mock(Transaction.class);

        when(
            repository
                .findFirstByDescriptionIgnoreCaseAndAmountAndTypeAndCategoryAndCreatedAtAfterOrderByCreatedAtDesc(
                    eq("Supermercado"),
                    eq(new BigDecimal("45.00")),
                    eq(TransactionType.EXPENSE),
                    eq(Category.ALIMENTACAO),
                    any(LocalDateTime.class)
                )
        )
        .thenReturn(Optional.of(existing));

        Transaction result =
                service.createIdempotent(request);

        assertSame(existing, result);

        verify(repository, never())
                .save(any(Transaction.class));
    }
}