package com.fintech.smartspend.service;

import com.fintech.smartspend.model.Budget;
import com.fintech.smartspend.repository.BudgetRepository;
import com.fintech.smartspend.service.alert.AlertEvaluationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final AlertEvaluationService alertEvaluationService;

    public BudgetServiceImpl(BudgetRepository budgetRepository,
                             AlertEvaluationService alertEvaluationService) {
        this.budgetRepository = budgetRepository;
        this.alertEvaluationService = alertEvaluationService;
    }

    @Override
    public List<Budget> getAllBudgets() {
        return budgetRepository.findAll();
    }

    @Override
    public Budget saveOrUpdateBudget(Budget budget) {
        Optional<Budget> existing = budgetRepository.findByCategoryIgnoreCase(budget.getCategory());
        Budget saved;
        if (existing.isPresent()) {
            Budget current = existing.get();
            current.setMonthlyLimit(budget.getMonthlyLimit());
            if (budget.getAlertEmail() != null) {
                current.setAlertEmail(budget.getAlertEmail().isBlank() ? null : budget.getAlertEmail().trim());
            }
            saved = budgetRepository.save(current);
        } else {
            saved = budgetRepository.save(budget);
        }
        alertEvaluationService.evaluateBudgetLimit(saved);
        return saved;
    }

    @Override
    public void deleteBudget(Long id) {
        budgetRepository.deleteById(id);
    }
}
