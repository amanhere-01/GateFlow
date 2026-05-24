package com.gateflow.planservice.dto;

import com.gateflow.planservice.entity.SubscriptionStatus;
import com.gateflow.planservice.entity.TenantSubscription;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class SubscriptionResponse {

    private UUID id;
    private UUID tenantId;
    private PlanResponse plan;
    private SubscriptionStatus status;
    private LocalDate billingCycleStart;
    private LocalDate billingCycleEnd;
    private Instant upgradedAt;
    private Instant cancelledAt;
    private Instant createdAt;
    private int version;

    public static SubscriptionResponse from(TenantSubscription sub) {
        return SubscriptionResponse.builder()
                .id(sub.getId())
                .tenantId(sub.getTenantId())
                .plan(PlanResponse.from(sub.getPlan()))
                .status(sub.getStatus())
                .billingCycleStart(sub.getBillingCycleStart())
                .billingCycleEnd(sub.getBillingCycleEnd())
                .upgradedAt(sub.getUpgradedAt())
                .cancelledAt(sub.getCancelledAt())
                .createdAt(sub.getCreatedAt())
                .version(sub.getVersion())
                .build();
    }
}
