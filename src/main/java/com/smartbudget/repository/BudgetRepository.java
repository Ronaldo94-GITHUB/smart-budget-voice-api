package com.smartbudget.repository;

import com.smartbudget.model.Budget;
import com.smartbudget.model.Category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BudgetRepository
        extends JpaRepository<Budget, Long> {

    Optional<Budget> findByCategoryAndMonthAndYear(
            Category category,
            Integer month,
            Integer year
    );
}