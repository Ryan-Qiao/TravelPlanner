package com.aitravelplanner.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_plan_id", nullable = false)
    @JsonIgnore
    private TravelPlan travelPlan;

    private String category; // 费用类别：交通、住宿、餐饮、景点、购物等
    private String description;
    private Double amount;
    private String currency; // 货币单位，默认CNY

    @Column(name = "expense_date")
    private LocalDateTime expenseDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (expenseDate == null) {
            expenseDate = LocalDateTime.now();
        }
        createdAt = LocalDateTime.now();
        if (currency == null) {
            currency = "CNY";
        }
    }
}

