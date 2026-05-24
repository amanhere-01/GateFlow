package com.gateflow.planservice.service;

import com.gateflow.planservice.dto.SubscriptionResponse;
import com.gateflow.planservice.entity.Plan;
import com.gateflow.planservice.entity.PlanName;
import com.gateflow.planservice.entity.SubscriptionStatus;
import com.gateflow.planservice.entity.TenantSubscription;
import com.gateflow.planservice.exception.PlanNotFoundException;
import com.gateflow.planservice.exception.SubscriptionNotFoundException;
import com.gateflow.planservice.repository.PlanRepository;
import com.gateflow.planservice.repository.TenantSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TenantSubscriptionService {
    private final TenantSubscriptionRepository subscriptionRepo;
    private final PlanRepository planRepo;


    @Transactional
    public void assignFreePlan(String tenantIdStr) {
        UUID tenantId = UUID.fromString(tenantIdStr);

        // Idempotency guard
        if (subscriptionRepo.existsByTenantId(tenantId)) {
            log.warn("assignFreePlan called but subscription already exists — tenantId={}", tenantId);
            return;
        }

        Plan freePlan = planRepo.findByName(PlanName.FREE)
                .orElseThrow(() -> new RuntimeException("FREE plan not found"));

        LocalDate cycleStart = LocalDate.now();
        LocalDate cycleEnd = cycleStart.plusMonths(1).minusDays(1);

        TenantSubscription sub = TenantSubscription.builder()
                .tenantId(tenantId)
                .plan(freePlan)
                .status(SubscriptionStatus.ACTIVE)
                .billingCycleStart(cycleStart)
                .billingCycleEnd(cycleEnd)
                .build();

        subscriptionRepo.save(sub);


        // Warm up the Redis quota cache immediately
//        cacheService.upsert(sub);

        log.info(
                "FREE plan assigned successfully tenantId={} planId={}",
                tenantId,
                freePlan.getId()
        );
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getMySubscription(UUID tenantId) {
        TenantSubscription sub = subscriptionRepo.findByTenantIdWithPlan(tenantId)
                .orElseThrow(() -> new SubscriptionNotFoundException(
                        "No subscription found for tenant: " + tenantId));
        return SubscriptionResponse.from(sub);
    }

    @Transactional
    public SubscriptionResponse upgradePlan(UUID tenantId, UUID targetPlanId) {
        return changePlan(tenantId, targetPlanId, "UPGRADE");
    }

    @Transactional
    public SubscriptionResponse downgradePlan(UUID tenantId, UUID targetPlanId) {
        return changePlan(tenantId, targetPlanId, "DOWNGRADE");
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private SubscriptionResponse changePlan(UUID tenantId, UUID targetPlanId, String reason) {
        TenantSubscription sub = subscriptionRepo.findByTenantIdWithPlan(tenantId)
                .orElseThrow(() -> new SubscriptionNotFoundException(
                        "No subscription found for tenant: " + tenantId));

        Plan currentPlan = sub.getPlan();

        if (currentPlan.getId().equals(targetPlanId)) {
            throw new IllegalStateException(
                    "Tenant is already on plan: " + currentPlan.getName());
        }

        Plan targetPlan = planRepo.findByIdAndIsActiveTrue(targetPlanId)
                .orElseThrow(() -> new PlanNotFoundException(
                        "Target plan not found or inactive: " + targetPlanId));

        // Swap plan, reset billing cycle, stamp timestamp
        sub.setPlan(targetPlan);
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setBillingCycleStart(LocalDate.now());
        sub.setBillingCycleEnd(LocalDate.now().plusMonths(1).minusDays(1));
        sub.setUpgradedAt(Instant.now());

        sub = subscriptionRepo.save(sub);  // optimistic lock version bumped here

        // Audit trail
//        recordHistory(tenantId, currentPlan, targetPlan, reason);

        // Immediately update Redis so new rate limit is effective NOW
//        cacheService.upsert(sub);

        // Async event so Gateway and Key Service can also clear their caches
//        planChangedProducer.publish(new PlanChangedEvent(
//                tenantId.toString(),
//                targetPlan.getId().toString(),
//                targetPlan.getRequestsPerMinute(),
//                targetPlan.getRequestsPerHour(),
//                targetPlan.getAlgorithm(),
//                targetPlan.getName()
//        ));

        log.info("Plan changed [{}] — tenantId={} from={} to={}",
                reason, tenantId, currentPlan.getName(), targetPlan.getName());

        return SubscriptionResponse.from(sub);
    }
}
