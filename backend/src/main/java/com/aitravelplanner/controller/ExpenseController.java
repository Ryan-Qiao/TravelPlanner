package com.aitravelplanner.controller;

import com.aitravelplanner.entity.Expense;
import com.aitravelplanner.service.ExpenseService;
import com.aitravelplanner.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
@RequiredArgsConstructor
@CrossOrigin
public class ExpenseController {

    private final ExpenseService expenseService;
    private final JwtUtil jwtUtil;

    private Long getUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("未授权");
    }

    @PostMapping("/{planId}")
    public ResponseEntity<Expense> addExpense(
            @RequestHeader("Authorization") String token,
            @PathVariable Long planId,
            @RequestBody Expense expense) {
        Long userId = getUserIdFromToken(token);
        return ResponseEntity.ok(expenseService.addExpense(planId, userId, expense));
    }

    @GetMapping("/{planId}")
    public ResponseEntity<List<Expense>> getExpenses(
            @RequestHeader("Authorization") String token,
            @PathVariable Long planId) {
        Long userId = getUserIdFromToken(token);
        return ResponseEntity.ok(expenseService.getExpenses(planId, userId));
    }

    @GetMapping("/{planId}/statistics")
    public ResponseEntity<Map<String, Object>> getExpenseStatistics(
            @RequestHeader("Authorization") String token,
            @PathVariable Long planId) {
        Long userId = getUserIdFromToken(token);
        return ResponseEntity.ok(expenseService.getExpenseStatistics(planId, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        expenseService.deleteExpense(id, userId);
        return ResponseEntity.noContent().build();
    }
}

