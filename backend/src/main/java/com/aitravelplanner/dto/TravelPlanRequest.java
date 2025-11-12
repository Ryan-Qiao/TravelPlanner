package com.aitravelplanner.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TravelPlanRequest {
    @NotBlank(message = "目的地不能为空")
    private String destination;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    private Integer duration;
    private Double budget;
    private Integer travelers;
    private String preferences; // JSON字符串或文本描述
    private String title;
}

