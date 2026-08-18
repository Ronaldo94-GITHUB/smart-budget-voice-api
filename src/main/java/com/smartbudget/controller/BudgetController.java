package com.smartbudget.controller;

import com.smartbudget.dto.BudgetRequest;
import com.smartbudget.dto.BudgetStatusResponse;
import com.smartbudget.model.Budget;
import com.smartbudget.model.Category;
import com.smartbudget.service.BudgetService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(
            BudgetService service
    ) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Budget> save(
            @Valid
            @RequestBody BudgetRequest request
    ) {

        return ResponseEntity.ok(
                service.save(request)
        );
    }

    @GetMapping
    public List<Budget> findAll() {
        return service.findAll();
    }

    @GetMapping("/status")
    public BudgetStatusResponse status(
            @RequestParam Category category,
            @RequestParam Integer month,
            @RequestParam Integer year
    ) {

        return service.getStatus(
                category,
                month,
                year
        );
    }
}