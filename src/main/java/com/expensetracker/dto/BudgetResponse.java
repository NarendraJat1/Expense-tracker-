package com.expensetracker.dto;

import com.expensetracker.entity.Budget;

import java.math.BigDecimal;

public class BudgetResponse {
    private Long id;
    private Long categoryId;
    private String categoryName;
    private String month;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private boolean exceeded;

    public BudgetResponse(Budget budget, BigDecimal spentAmount) {
        this.id = budget.getId();
        this.categoryId = budget.getCategory().getId();
        this.categoryName = budget.getCategory().getName();
        this.month = budget.getMonth();
        this.limitAmount = budget.getLimitAmount();
        this.spentAmount = spentAmount;
        this.remainingAmount = budget.getLimitAmount().subtract(spentAmount);
        this.exceeded = spentAmount.compareTo(budget.getLimitAmount()) > 0;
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

    public String getMonth() {
        return month;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public boolean isExceeded() {
        return exceeded;
    }
}
