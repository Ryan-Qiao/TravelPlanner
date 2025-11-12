package com.aitravelplanner.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * AI行程规划服务
 * 使用LangChain4j和OpenAI进行智能行程规划
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AITravelPlanningService {

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    @Value("${openai.temperature:0.7}")
    private double temperature;

    @Value("${openai.max-tokens:2000}")
    private int maxTokens;

    private ChatLanguageModel chatModel;

    private ChatLanguageModel getChatModel() {
        if (chatModel == null) {
            if (apiKey == null || apiKey.isBlank()) {
                log.warn("OpenAI API key 未配置，AI功能将返回fallback计划");
                return null;
            }
            try {
                chatModel = OpenAiChatModel.builder()
                        .apiKey(apiKey)
                        .baseUrl(baseUrl)
                        .modelName(model)
                        .temperature(temperature)
                        .maxTokens(maxTokens)
                        .timeout(Duration.ofSeconds(60))
                        .build();
            } catch (Exception e) {
                log.warn("初始化OpenAI模型失败，使用fallback：{}", e.getMessage());
                chatModel = null;
            }
        }
        return chatModel;
    }

    /**
     * 根据用户需求生成旅行计划
     */
    public Map<String, Object> generateTravelPlan(String destination, Integer duration, 
                                                   Double budget, Integer travelers, 
                                                   String preferences) {
        ChatLanguageModel modelRef = getChatModel();
        if (modelRef == null) {
            return createFallbackPlan("AI未启用或初始化失败", destination, duration, budget, travelers);
        }
        try {
            String prompt = buildPlanningPrompt(destination, duration, budget, travelers, preferences);
            String response = modelRef.generate(prompt);
            return parseAIResponse(response, destination, duration, budget, travelers);
        } catch (Exception e) {
            log.warn("AI行程规划失败，返回fallback: {}", e.getMessage());
            return createFallbackPlan("AI调用失败: " + e.getMessage(), destination, duration, budget, travelers);
        }
    }

    /**
     * 构建规划提示词
     */
    private String buildPlanningPrompt(String destination, Integer duration, 
                                      Double budget, Integer travelers, 
                                      String preferences) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的旅行规划师。请根据以下信息生成一份详细的旅行计划，并以JSON格式返回。\n\n");
        prompt.append("目的地：").append(destination).append("\n");
        prompt.append("旅行天数：").append(duration != null ? duration : "未指定").append("天\n");
        prompt.append("预算：").append(budget != null ? budget + "元" : "未指定").append("\n");
        prompt.append("同行人数：").append(travelers != null ? travelers : "未指定").append("人\n");
        
        if (preferences != null && !preferences.isEmpty()) {
            prompt.append("旅行偏好：").append(preferences).append("\n");
        }
        
        prompt.append("\n请生成包含以下内容的详细行程计划：\n");
        prompt.append("1. 每日详细行程安排（包括日期、时间、地点、活动）\n");
        prompt.append("2. 推荐的住宿地点和价格范围\n");
        prompt.append("3. 推荐的餐厅和美食\n");
        prompt.append("4. 交通方式和费用估算\n");
        prompt.append("5. 景点推荐和门票信息\n");
        prompt.append("6. 预算分配建议\n");
        prompt.append("7. 实用贴士和注意事项\n\n");
        
        prompt.append("请以以下JSON格式返回（确保是有效的JSON）：\n");
        prompt.append("{\n");
        prompt.append("  \"title\": \"旅行计划标题\",\n");
        prompt.append("  \"summary\": \"行程概要\",\n");
        prompt.append("  \"dailyItinerary\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"day\": 1,\n");
        prompt.append("      \"date\": \"2024-01-01\",\n");
        prompt.append("      \"activities\": [\n");
        prompt.append("        {\n");
        prompt.append("          \"time\": \"09:00\",\n");
        prompt.append("          \"location\": \"地点名称\",\n");
        prompt.append("          \"activity\": \"活动描述\",\n");
        prompt.append("          \"cost\": 100,\n");
        prompt.append("          \"type\": \"景点/餐饮/交通/住宿\"\n");
        prompt.append("        }\n");
        prompt.append("      ]\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"accommodations\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"酒店名称\",\n");
        prompt.append("      \"location\": \"位置\",\n");
        prompt.append("      \"priceRange\": \"价格范围\",\n");
        prompt.append("      \"recommendation\": \"推荐理由\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"restaurants\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"name\": \"餐厅名称\",\n");
        prompt.append("      \"cuisine\": \"菜系\",\n");
        prompt.append("      \"priceRange\": \"价格范围\",\n");
        prompt.append("      \"recommendation\": \"推荐理由\"\n");
        prompt.append("    }\n");
        prompt.append("  ],\n");
        prompt.append("  \"transportation\": {\n");
        prompt.append("    \"toDestination\": \"前往目的地的交通方式\",\n");
        prompt.append("    \"localTransport\": \"当地交通方式\",\n");
        prompt.append("    \"estimatedCost\": 500\n");
        prompt.append("  },\n");
        prompt.append("  \"budgetBreakdown\": {\n");
        prompt.append("    \"accommodation\": 2000,\n");
        prompt.append("    \"food\": 1500,\n");
        prompt.append("    \"transportation\": 1000,\n");
        prompt.append("    \"attractions\": 800,\n");
        prompt.append("    \"shopping\": 500,\n");
        prompt.append("    \"other\": 200,\n");
        prompt.append("    \"total\": 6000\n");
        prompt.append("  },\n");
        prompt.append("  \"tips\": [\"实用贴士1\", \"实用贴士2\"]\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }

    /**
     * 解析AI响应
     */
    private Map<String, Object> parseAIResponse(String response, String destination, 
                                                 Integer duration, Double budget, 
                                                 Integer travelers) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 尝试提取JSON部分
            String jsonStr = extractJsonFromResponse(response);
            
            // 如果无法解析JSON，则创建结构化数据
            if (jsonStr == null || jsonStr.isEmpty()) {
                result = createFallbackPlan(response, destination, duration, budget, travelers);
            } else {
                // 这里可以添加JSON解析逻辑
                // 为了简化，暂时使用fallback
                result = createFallbackPlan(response, destination, duration, budget, travelers);
            }
        } catch (Exception e) {
            log.warn("解析AI响应失败，使用fallback方案", e);
            result = createFallbackPlan(response, destination, duration, budget, travelers);
        }
        
        return result;
    }

    /**
     * 从响应中提取JSON
     */
    private String extractJsonFromResponse(String response) {
        int start = response.indexOf("{");
        int end = response.lastIndexOf("}") + 1;
        if (start >= 0 && end > start) {
            return response.substring(start, end);
        }
        return null;
    }

    /**
     * 创建备用计划（当JSON解析失败时）
     */
    private Map<String, Object> createFallbackPlan(String aiResponse, String destination,
                                                    Integer duration, Double budget,
                                                    Integer travelers) {
        Map<String, Object> plan = new HashMap<>();
        plan.put("title", destination + " " + (duration != null ? duration + "天" : "") + "旅行计划");
        plan.put("summary", aiResponse);
        plan.put("destination", destination);
        plan.put("duration", duration);
        plan.put("budget", budget);
        plan.put("travelers", travelers);
        plan.put("rawResponse", aiResponse);
        return plan;
    }

    /**
     * 优化预算分配
     */
    public Map<String, Object> optimizeBudget(Double totalBudget, Integer duration, 
                                              Integer travelers, String destination) {
        String prompt = String.format(
            "请为%d天的%s旅行优化预算分配。总预算：%.2f元，同行人数：%d人。\n" +
            "请提供详细的预算分配建议，包括住宿、餐饮、交通、景点、购物等各项费用的合理分配比例和金额。",
            duration != null ? duration : 5, destination, totalBudget != null ? totalBudget : 10000, 
            travelers != null ? travelers : 2
        );
        
        ChatLanguageModel modelRef = getChatModel();
        if (modelRef == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("optimization", "AI未启用或初始化失败");
            result.put("totalBudget", totalBudget);
            result.put("duration", duration);
            result.put("travelers", travelers);
            return result;
        }
        String response = modelRef.generate(prompt);
        
        Map<String, Object> result = new HashMap<>();
        result.put("optimization", response);
        result.put("totalBudget", totalBudget);
        result.put("duration", duration);
        result.put("travelers", travelers);
        
        return result;
    }
}

