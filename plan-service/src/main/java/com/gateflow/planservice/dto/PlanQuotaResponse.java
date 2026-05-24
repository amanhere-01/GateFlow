package com.gateflow.planservice.dto;

import com.gateflow.planservice.entity.PlanName;
import com.gateflow.planservice.entity.RateLimitAlgorithm;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlanQuotaResponse {

    private PlanName planName;

    private Integer requestsPerMinute;

    private Integer requestsPerHour;

    private Integer requestsPerDay;

    private Integer requestsPerMonth;

    private RateLimitAlgorithm algorithm;
}
