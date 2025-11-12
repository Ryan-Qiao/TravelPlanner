package com.aitravelplanner.controller;

import com.aitravelplanner.dto.TravelPlanRequest;
import com.aitravelplanner.entity.TravelPlan;
import com.aitravelplanner.service.TravelPlanService;
import com.aitravelplanner.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/travel-plans")
@RequiredArgsConstructor
@CrossOrigin
public class TravelPlanController {

    private final TravelPlanService travelPlanService;
    private final JwtUtil jwtUtil;

    private Long getUserIdFromToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.extractUserId(token);
        }
        throw new RuntimeException("未授权");
    }

    @PostMapping
    public ResponseEntity<TravelPlan> createTravelPlan(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody TravelPlanRequest request) {
        Long userId = getUserIdFromToken(token);
        return ResponseEntity.ok(travelPlanService.createTravelPlan(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<TravelPlan>> getUserTravelPlans(
            @RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        return ResponseEntity.ok(travelPlanService.getUserTravelPlans(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTravelPlan(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        TravelPlan plan = travelPlanService.getTravelPlan(id, userId);
        Map<String, Object> result = travelPlanService.parseItinerary(plan);
        result.put("id", plan.getId());
        result.put("title", plan.getTitle());
        result.put("destination", plan.getDestination());
        result.put("startDate", plan.getStartDate());
        result.put("endDate", plan.getEndDate());
        result.put("duration", plan.getDuration());
        result.put("budget", plan.getBudget());
        result.put("travelers", plan.getTravelers());
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TravelPlan> updateTravelPlan(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id,
            @Valid @RequestBody TravelPlanRequest request) {
        Long userId = getUserIdFromToken(token);
        return ResponseEntity.ok(travelPlanService.updateTravelPlan(id, userId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTravelPlan(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = getUserIdFromToken(token);
        travelPlanService.deleteTravelPlan(id, userId);
        return ResponseEntity.noContent().build();
    }
}

