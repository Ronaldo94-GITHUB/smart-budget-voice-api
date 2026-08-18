package com.smartbudget.repository;

import com.smartbudget.model.Category;
import com.smartbudget.model.Transaction;
import com.smartbudget.model.TransactionType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction>
    findByTypeAndCategoryAndCreatedAtBetween(
            TransactionType type,
            Category category,
            LocalDateTime start,
            LocalDateTime end
    );

    Optional<Transaction>
    findFirstByDescriptionIgnoreCaseAndAmountAndTypeAndCategoryAndCreatedAtAfterOrderByCreatedAtDesc(
            String description,
            BigDecimal amount,
            TransactionType type,
            Category category,
            LocalDateTime createdAt
    );
}