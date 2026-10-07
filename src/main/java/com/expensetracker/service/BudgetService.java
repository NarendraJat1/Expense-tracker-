package com.expensetracker.service;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.entity.Budget;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;

    public BudgetService(BudgetRepository budgetRepository,
                          CategoryRepository categoryRepository,
                          ExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<BudgetResponse> getForUserAndMonth(Long userId, String month) {
        return budgetRepository.findByUserIdAndMonth(userId, month)
                .stream()
                .map(budget -> new BudgetResponse(budget, spentForBudget(userId, budget)))
                .collect(Collectors.toList());
    }

    public BudgetResponse create(User user, BudgetRequest request) {
        validateMonth(request.getMonth());

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new NoSuchElementException("Category not found"));

        Budget budget = budgetRepository
                .findByUserIdAndCategoryIdAndMonth(user.getId(), category.getId(), request.getMonth())
                .orElseGet(Budget::new);

        budget.setUser(user);
        budget.setCategory(category);
        budget.setMonth(request.getMonth());
        budget.setLimitAmount(request.getLimitAmount());

        Budget saved = budgetRepository.save(budget);
        return new BudgetResponse(saved, spentForBudget(user.getId(), saved));
    }

    public void delete(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new NoSuchElementException("Budget not found"));

        if (!budget.getUser().getId().equals(userId)) {
            throw new SecurityException("You are not allowed to delete this budget");
        }

        budgetRepository.delete(budget);
    }

    private BigDecimal spentForBudget(Long userId, Budget budget) {
        YearMonth ym = YearMonth.parse(budget.getMonth());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Expense> expenses = expenseRepository.findByUserIdAndCategoryIdAndDateBetween(
                userId, budget.getCategory().getId(), start, end);

        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validateMonth(String month) {
        try {
            YearMonth.parse(month);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Month must be in YYYY-MM format");
        }
    }
}
