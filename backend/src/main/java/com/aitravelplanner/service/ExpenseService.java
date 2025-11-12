package com.aitravelplanner.service;

import com.aitravelplanner.entity.Expense;
import com.aitravelplanner.entity.TravelPlan;
import com.aitravelplanner.repository.ExpenseRepository;
import com.aitravelplanner.repository.TravelPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final TravelPlanRepository travelPlanRepository;

    /**
     * 添加费用记录
     */
    @Transactional
    public Expense addExpense(Long planId, Long userId, Expense expense) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("旅行计划不存在"));
        
        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权访问该旅行计划");
        }
        
        expense.setTravelPlan(plan);
        return expenseRepository.save(expense);
    }

    /**
     * 获取旅行计划的所有费用
     */
    public List<Expense> getExpenses(Long planId, Long userId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("旅行计划不存在"));
        
        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权访问该旅行计划");
        }
        
        return expenseRepository.findByTravelPlanId(planId);
    }

    /**
     * 获取费用统计
     */
    public Map<String, Object> getExpenseStatistics(Long planId, Long userId) {
        List<Expense> expenses = getExpenses(planId, userId);
        
        double total = expenses.stream()
                .mapToDouble(e -> e.getAmount() != null ? e.getAmount() : 0)
                .sum();
        
        Map<String, Double> byCategory = new HashMap<>();
        for (Expense expense : expenses) {
            String category = expense.getCategory() != null ? expense.getCategory() : "其他";
            byCategory.put(category, 
                byCategory.getOrDefault(category, 0.0) + 
                (expense.getAmount() != null ? expense.getAmount() : 0));
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("byCategory", byCategory);
        stats.put("count", expenses.size());
        
        return stats;
    }

    /**
     * 删除费用记录
     */
    @Transactional
    public void deleteExpense(Long expenseId, Long userId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("费用记录不存在"));
        
        if (!expense.getTravelPlan().getUser().getId().equals(userId)) {
            throw new RuntimeException("无权删除该费用记录");
        }
        
        expenseRepository.delete(expense);
    }
}

