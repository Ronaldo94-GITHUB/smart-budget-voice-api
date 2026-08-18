package com.smartbudget.dto;

import com.smartbudget.model.Category;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BudgetRequest(

        @NotNull
        Category category,

        @NotNull
        @Positive
        BigDecimal limitAmount,

        @NotNull
        @Min(1)
        @Max(12)
        Integer month,

        @NotNull
        @Min(2000)
        Integer year
) {
}