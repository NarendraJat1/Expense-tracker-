package com.expensetracker.dto;

import com.expensetracker.entity.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseResponse {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
    private LocalDate date;
    private String description;

    public ExpenseResponse(Expense expense) {
        this.id = expense.getId();
        this.categoryId = expense.getCategory().getId();
        this.categoryName = expense.getCategory().getName();
        this.amount = expense.getAmount();
        this.date = expense.getDate();
        this.description = expense.getDescription();
    }

    public Long getId() {
        return id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }
}
