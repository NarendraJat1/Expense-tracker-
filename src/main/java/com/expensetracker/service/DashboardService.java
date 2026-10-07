package com.expensetracker.service;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.Income;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.IncomeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    public DashboardService(IncomeRepository incomeRepository, ExpenseRepository expenseRepository) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
    }

    public DashboardResponse getSummary(Long userId, String month) {
        YearMonth ym = (month != null && !month.isBlank()) ? YearMonth.parse(month) : YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Income> incomeList = incomeRepository.findByUserIdAndDateBetween(userId, start, end);
        List<Expense> expenseList = expenseRepository.findByUserIdAndDateBetween(userId, start, end);

        BigDecimal totalIncome = incomeList.stream()
                .map(Income::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = expenseList.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<String, BigDecimal> expenseByCategory = expenseList.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCategory().getName(),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));

        List<IncomeResponse> recentIncome = incomeList.stream()
                .sorted(Comparator.comparing(Income::getDate).reversed())
                .limit(5)
                .map(IncomeResponse::new)
                .collect(Collectors.toList());

        List<ExpenseResponse> recentExpenses = expenseList.stream()
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .limit(5)
                .map(ExpenseResponse::new)
                .collect(Collectors.toList());

        return new DashboardResponse(totalIncome, totalExpense, balance, expenseByCategory, recentIncome, recentExpenses);
    }
}
