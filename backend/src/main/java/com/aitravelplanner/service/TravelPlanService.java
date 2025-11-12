package com.aitravelplanner.service;

import com.aitravelplanner.dto.TravelPlanRequest;
import com.aitravelplanner.entity.TravelPlan;
import com.aitravelplanner.entity.User;
import com.aitravelplanner.repository.TravelPlanRepository;
import com.aitravelplanner.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TravelPlanService {

    private final TravelPlanRepository travelPlanRepository;
    private final UserRepository userRepository;
    private final AITravelPlanningService aiPlanningService;
    private final ObjectMapper objectMapper;

    /**
     * 创建旅行计划
     */
    @Transactional
    public TravelPlan createTravelPlan(Long userId, TravelPlanRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 计算天数
        Integer duration = request.getDuration();
        if (duration == null && request.getStartDate() != null && request.getEndDate() != null) {
            duration = (int) ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        }

        // 调用AI生成行程
        Map<String, Object> aiPlan = aiPlanningService.generateTravelPlan(
                request.getDestination(),
                duration,
                request.getBudget(),
                request.getTravelers(),
                request.getPreferences()
        );

        // 创建旅行计划实体
        TravelPlan plan = new TravelPlan();
        plan.setUser(user);
        plan.setTitle(request.getTitle() != null ? request.getTitle() : 
                     (String) aiPlan.getOrDefault("title", request.getDestination() + "旅行计划"));
        plan.setDestination(request.getDestination());
        plan.setStartDate(request.getStartDate());
        plan.setEndDate(request.getEndDate());
        plan.setDuration(duration);
        plan.setBudget(request.getBudget());
        plan.setTravelers(request.getTravelers());
        plan.setPreferences(request.getPreferences());
        
        try {
            plan.setItinerary(objectMapper.writeValueAsString(aiPlan));
        } catch (Exception e) {
            log.error("序列化行程数据失败", e);
            plan.setItinerary(aiPlan.toString());
        }

        return travelPlanRepository.save(plan);
    }

    /**
     * 获取用户的所有旅行计划
     */
    public List<TravelPlan> getUserTravelPlans(Long userId) {
        return travelPlanRepository.findByUserId(userId);
    }

    /**
     * 获取旅行计划详情
     */
    public TravelPlan getTravelPlan(Long planId, Long userId) {
        TravelPlan plan = travelPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("旅行计划不存在"));
        
        if (!plan.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权访问该旅行计划");
        }
        
        return plan;
    }

    /**
     * 更新旅行计划
     */
    @Transactional
    public TravelPlan updateTravelPlan(Long planId, Long userId, TravelPlanRequest request) {
        TravelPlan plan = getTravelPlan(planId, userId);
        
        if (request.getDestination() != null) {
            plan.setDestination(request.getDestination());
        }
        if (request.getStartDate() != null) {
            plan.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            plan.setEndDate(request.getEndDate());
        }
        if (request.getDuration() != null) {
            plan.setDuration(request.getDuration());
        }
        if (request.getBudget() != null) {
            plan.setBudget(request.getBudget());
        }
        if (request.getTravelers() != null) {
            plan.setTravelers(request.getTravelers());
        }
        if (request.getPreferences() != null) {
            plan.setPreferences(request.getPreferences());
        }
        if (request.getTitle() != null) {
            plan.setTitle(request.getTitle());
        }

        return travelPlanRepository.save(plan);
    }

    /**
     * 删除旅行计划
     */
    @Transactional
    public void deleteTravelPlan(Long planId, Long userId) {
        TravelPlan plan = getTravelPlan(planId, userId);
        travelPlanRepository.delete(plan);
    }

    /**
     * 解析行程数据
     */
    public Map<String, Object> parseItinerary(TravelPlan plan) {
        try {
            if (plan.getItinerary() != null && !plan.getItinerary().isEmpty()) {
                return objectMapper.readValue(
                        plan.getItinerary(),
                        new TypeReference<Map<String, Object>>() {}
                );
            }
        } catch (Exception e) {
            log.error("解析行程数据失败", e);
        }
        return new HashMap<>();
    }
}

