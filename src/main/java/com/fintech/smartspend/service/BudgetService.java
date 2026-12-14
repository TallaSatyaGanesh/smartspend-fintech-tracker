package com.fintech.smartspend.service;

import com.fintech.smartspend.model.Budget;

import java.util.List;

public interface BudgetService {
    List<Budget> getAllBudgets();
    Budget saveOrUpdateBudget(Budget budget);
    void deleteBudget(Long id);
}
