package com.expensetracker.service;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.entity.Income;
import com.expensetracker.entity.User;
import com.expensetracker.repository.IncomeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;

    public IncomeService(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    public List<IncomeResponse> getAllForUser(Long userId) {
        return incomeRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(IncomeResponse::new)
                .collect(Collectors.toList());
    }

    public IncomeResponse create(User user, IncomeRequest request) {
        Income income = new Income();
        income.setUser(user);
        income.setSource(request.getSource());
        income.setAmount(request.getAmount());
        income.setDate(request.getDate());
        income.setDescription(request.getDescription());
        return new IncomeResponse(incomeRepository.save(income));
    }

    public IncomeResponse update(Long userId, Long incomeId, IncomeRequest request) {
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new NoSuchElementException("Income record not found"));

        if (!income.getUser().getId().equals(userId)) {
            throw new SecurityException("You are not allowed to modify this record");
        }

        income.setSource(request.getSource());
        income.setAmount(request.getAmount());
        income.setDate(request.getDate());
        income.setDescription(request.getDescription());
        return new IncomeResponse(incomeRepository.save(income));
    }

    public void delete(Long userId, Long incomeId) {
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new NoSuchElementException("Income record not found"));

        if (!income.getUser().getId().equals(userId)) {
            throw new SecurityException("You are not allowed to delete this record");
        }

        incomeRepository.delete(income);
    }
}
