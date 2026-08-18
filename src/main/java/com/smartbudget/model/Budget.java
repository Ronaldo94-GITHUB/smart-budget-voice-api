package com.smartbudget.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "budgets",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_budget_category_month_year",
                        columnNames = {
                                "category",
                                "budget_month",
                                "budget_year"
                        }
                )
        }
)
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Column(
            name = "limit_amount",
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal limitAmount;

    @Column(
            name = "budget_month",
            nullable = false
    )
    private Integer month;

    @Column(
            name = "budget_year",
            nullable = false
    )
    private Integer year;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Budget() {
    }

    public Budget(
            Category category,
            BigDecimal limitAmount,
            Integer month,
            Integer year
    ) {
        this.category = category;
        this.limitAmount = limitAmount;
        this.month = month;
        this.year = year;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public Integer getMonth() {
        return month;
    }

    public Integer getYear() {
        return year;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void updateLimitAmount(
            BigDecimal limitAmount
    ) {
        this.limitAmount = limitAmount;
    }
}