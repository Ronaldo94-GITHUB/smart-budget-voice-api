package com.smartbudget.dto;

import com.smartbudget.model.Category;

import java.math.BigDecimal;

public record BudgetStatusResponse(
        Category category,
        Integer month,
        Integer year,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount
) {
}