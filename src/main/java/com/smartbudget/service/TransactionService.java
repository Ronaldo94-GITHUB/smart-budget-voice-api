package com.smartbudget.service;

import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.model.Transaction;
import com.smartbudget.model.TransactionType;
import com.smartbudget.repository.TransactionRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private static final Duration TOOL_DUPLICATE_WINDOW =
            Duration.ofSeconds(10);

    private final TransactionRepository repository;

    public TransactionService(
            TransactionRepository repository
    ) {
        this.repository = repository;
    }

    public Transaction create(
            TransactionRequest request
    ) {
        Transaction transaction =
                new Transaction(
                        request.description(),
                        request.amount(),
                        request.type(),
                        request.category()
                );

        return repository.save(transaction);
    }

    public Transaction createIdempotent(
            TransactionRequest request
    ) {
        LocalDateTime threshold =
                LocalDateTime
                    .now()
                    .minus(TOOL_DUPLICATE_WINDOW);

        return repository
                .findFirstByDescriptionIgnoreCaseAndAmountAndTypeAndCategoryAndCreatedAtAfterOrderByCreatedAtDesc(
                        request.description(),
                        request.amount(),
                        request.type(),
                        request.category(),
                        threshold
                )
                .orElseGet(
                        () -> create(request)
                );
    }

    public List<Transaction> findAll() {
        return repository.findAll();
    }

    public Transaction findById(
            Long id
    ) {
        return repository
                .findById(id)
                .orElseThrow(
                        () ->
                            new IllegalArgumentException(
                                "Transacao nao encontrada: " + id
                            )
                );
    }

    public BigDecimal calculateBalance() {
        return repository
                .findAll()
                .stream()
                .map(
                    transaction -> {
                        if (
                            transaction.getType() ==
                            TransactionType.INCOME
                        ) {
                            return transaction.getAmount();
                        }

                        return transaction
                                .getAmount()
                                .negate();
                    }
                )
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}