package com.smartbudget.dto;

import com.smartbudget.model.Category;
import com.smartbudget.model.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionRequest(

        @NotBlank
        String description,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotNull
        TransactionType type,

        @NotNull
        Category category
) {
}