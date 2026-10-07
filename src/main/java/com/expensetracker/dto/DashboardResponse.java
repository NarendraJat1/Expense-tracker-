package com.expensetracker.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardResponse {
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private Map<String, BigDecimal> expenseByCategory;
    private List<IncomeResponse> recentIncome;
    private List<ExpenseResponse> recentExpenses;

    public DashboardResponse(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance,
                              Map<String, BigDecimal> expenseByCategory,
                              List<IncomeResponse> recentIncome,
                              List<ExpenseResponse> recentExpenses) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.expenseByCategory = expenseByCategory;
        this.recentIncome = recentIncome;
        this.recentExpenses = recentExpenses;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Map<String, BigDecimal> getExpenseByCategory() {
        return expenseByCategory;
    }

    public List<IncomeResponse> getRecentIncome() {
        return recentIncome;
    }

    public List<ExpenseResponse> getRecentExpenses() {
        return recentExpenses;
    }
}
