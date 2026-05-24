package com.gateflow.planservice.controller;

import com.gateflow.planservice.dto.ChangePlanRequest;
import com.gateflow.planservice.dto.SubscriptionResponse;
import com.gateflow.planservice.service.TenantSubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class TenantSubscriptionController {
    private final TenantSubscriptionService subscriptionService;

    @GetMapping("/me")
    public ResponseEntity<SubscriptionResponse> getMySubscription(
            @RequestHeader("X-Tenant-Id") String tenantIdStr) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        return ResponseEntity.ok(subscriptionService.getMySubscription(tenantId));
    }

    @PostMapping("/upgrade")
    public ResponseEntity<SubscriptionResponse> upgradePlan(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @Valid @RequestBody ChangePlanRequest request) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        UUID targetPlanId = UUID.fromString(request.getPlanId());
        return ResponseEntity.ok(subscriptionService.upgradePlan(tenantId, targetPlanId));
    }

    @PostMapping("/downgrade")
    public ResponseEntity<SubscriptionResponse> downgradePlan(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @Valid @RequestBody ChangePlanRequest request) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        UUID targetPlanId = UUID.fromString(request.getPlanId());
        return ResponseEntity.ok(subscriptionService.downgradePlan(tenantId, targetPlanId));
    }


}
