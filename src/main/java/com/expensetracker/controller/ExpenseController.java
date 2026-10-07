package com.expensetracker.controller;

import com.expensetracker.config.AuthUtil;
import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.entity.User;
import com.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final AuthUtil authUtil;

    public ExpenseController(ExpenseService expenseService, AuthUtil authUtil) {
        this.expenseService = expenseService;
        this.authUtil = authUtil;
    }

    @GetMapping
    public List<ExpenseResponse> getAll() {
        return expenseService.getAllForUser(authUtil.getCurrentUserId());
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody ExpenseRequest request) {
        User user = authUtil.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseService.create(user, request));
    }

    @PutMapping("/{id}")
    public ExpenseResponse update(@PathVariable Long id, @Valid @RequestBody ExpenseRequest request) {
        return expenseService.update(authUtil.getCurrentUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        expenseService.delete(authUtil.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
