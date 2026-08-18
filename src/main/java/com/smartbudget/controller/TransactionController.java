package com.smartbudget.controller;

import com.smartbudget.dto.TransactionRequest;
import com.smartbudget.model.Transaction;
import com.smartbudget.service.TransactionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(
            TransactionService service
    ) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Transaction> create(
            @Valid
            @RequestBody TransactionRequest request
    ) {

        Transaction transaction =
                service.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transaction);
    }

    @GetMapping
    public List<Transaction> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Transaction findById(
            @PathVariable Long id
    ) {
        return service.findById(id);
    }

    @GetMapping("/balance")
    public Map<String, BigDecimal> balance() {

        return Map.of(
                "balance",
                service.calculateBalance()
        );
    }
}