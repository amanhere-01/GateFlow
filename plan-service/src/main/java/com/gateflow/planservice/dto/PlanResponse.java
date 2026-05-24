package com.gateflow.planservice.dto;

import com.gateflow.planservice.entity.Plan;
import com.gateflow.planservice.entity.PlanName;
import com.gateflow.planservice.entity.RateLimitAlgorithm;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class PlanResponse {

    private UUID id;
    private PlanName name;
    private int requestsPerMinute;
    private int requestsPerHour;
    private int requestsPerDay;
    private int requestsPerMonth;
    private BigDecimal pricePerMonth;
    private RateLimitAlgorithm algorithm;
    private BigDecimal overagePricePerK;
    private boolean isActive;
    private Instant createdAt;

    public static PlanResponse from(Plan p) {
        return PlanResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .requestsPerMinute(p.getRequestsPerMinute())
                .requestsPerHour(p.getRequestsPerHour())
                .requestsPerDay(p.getRequestsPerDay())
                .requestsPerMonth(p.getRequestsPerMonth())
                .pricePerMonth(p.getPricePerMonth())
                .algorithm(p.getAlgorithm())
                .overagePricePerK(p.getOveragePricePerK())
                .isActive(p.getIsActive())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
