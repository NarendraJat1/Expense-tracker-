package com.expensetracker.controller;

import com.expensetracker.config.AuthUtil;
import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.entity.User;
import com.expensetracker.service.IncomeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/income")
public class IncomeController {

    private final IncomeService incomeService;
    private final AuthUtil authUtil;

    public IncomeController(IncomeService incomeService, AuthUtil authUtil) {
        this.incomeService = incomeService;
        this.authUtil = authUtil;
    }

    @GetMapping
    public List<IncomeResponse> getAll() {
        return incomeService.getAllForUser(authUtil.getCurrentUserId());
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> create(@Valid @RequestBody IncomeRequest request) {
        User user = authUtil.getCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(incomeService.create(user, request));
    }

    @PutMapping("/{id}")
    public IncomeResponse update(@PathVariable Long id, @Valid @RequestBody IncomeRequest request) {
        return incomeService.update(authUtil.getCurrentUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        incomeService.delete(authUtil.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
