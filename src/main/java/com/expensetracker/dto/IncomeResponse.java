package com.expensetracker.dto;

import com.expensetracker.entity.Income;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IncomeResponse {
    private Long id;
    private String source;
    private BigDecimal amount;
    private LocalDate date;
    private String description;

    public IncomeResponse(Income income) {
        this.id = income.getId();
        this.source = income.getSource();
        this.amount = income.getAmount();
        this.date = income.getDate();
        this.description = income.getDescription();
    }

    public Long getId() {
        return id;
    }

    public String getSource() {
        return source;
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
