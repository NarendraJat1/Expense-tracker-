package com.expensetracker.controller;

import com.expensetracker.config.AuthUtil;
import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.entity.User;
import com.expensetracker.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;
    private final AuthUtil authUtil;

    public BudgetController(BudgetService budgetService, AuthUtil authUtil) {
        this.budgetService = budgetService;
        this.authUtil = authUtil;
    }

    @GetMapping
    public List<BudgetResponse> getForMonth(@RequestParam(required = false) String month) {
        String targetMonth = (month != null && !month.isBlank()) ? month : YearMonth.now().toString();
        return budgetService.getForUserAndMonth(authUtil.getCurrentUserId(), targetMonth);
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> createOrUpdate(@Valid @RequestBody BudgetRequest request) {
        User user = authUtil.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetService.create(user, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        budgetService.delete(authUtil.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
