package com.gateflow.planservice.dto;

import com.gateflow.planservice.entity.RateLimitAlgorithm;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdatePlanRequest {

    @Size(max = 100)
    private String displayName;

    @Min(1)
    private Integer requestsPerMinute;

    @Min(1)
    private Integer requestsPerHour;

    @Min(1)
    private Integer requestsPerDay;

    @Min(1)
    private Integer requestsPerMonth;

    @DecimalMin("0.00")
    private BigDecimal pricePerMonth;

    @Pattern(regexp = "FIXED_WINDOW|SLIDING_WINDOW|TOKEN_BUCKET",
            message = "algorithm must be FIXED_WINDOW, SLIDING_WINDOW or TOKEN_BUCKET")
    private RateLimitAlgorithm algorithm;

    @DecimalMin("0.0000")
    private BigDecimal overagePricePerK;

    private Boolean isActive;
}