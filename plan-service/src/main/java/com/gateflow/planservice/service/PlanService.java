package com.gateflow.planservice.service;

import com.gateflow.planservice.dto.PlanResponse;
import com.gateflow.planservice.dto.UpdatePlanRequest;
import com.gateflow.planservice.entity.Plan;
import com.gateflow.planservice.exception.PlanNotFoundException;
import com.gateflow.planservice.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlanService {
    private final PlanRepository planRepository;


    @Transactional(readOnly = true)
    public PlanResponse getPlanById(UUID planId) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan not found: " + planId));
        return PlanResponse.from(plan);
    }

    @Transactional
    public PlanResponse updatePlan(UUID planId, UpdatePlanRequest req) {
        Plan plan = planRepository.findById(planId)
                .orElseThrow(() -> new PlanNotFoundException("Plan not found: " + planId));

        // Apply only non-null fields (patch semantics)
        if (req.getDisplayName() != null)      plan.setDisplayName(req.getDisplayName());
        if (req.getRequestsPerMinute() != null) plan.setRequestsPerMinute(req.getRequestsPerMinute());
        if (req.getRequestsPerHour() != null)   plan.setRequestsPerHour(req.getRequestsPerHour());
        if (req.getRequestsPerDay() != null)    plan.setRequestsPerDay(req.getRequestsPerDay());
        if (req.getRequestsPerMonth() != null)  plan.setRequestsPerMonth(req.getRequestsPerMonth());
        if (req.getPricePerMonth() != null)     plan.setPricePerMonth(req.getPricePerMonth());
        if (req.getAlgorithm() != null)         plan.setAlgorithm(req.getAlgorithm());
        if (req.getOveragePricePerK() != null)  plan.setOveragePricePerK(req.getOveragePricePerK());
        if (req.getIsActive() != null)          plan.setIsActive(req.getIsActive());

        plan = planRepository.save(plan);
        log.info("Plan updated — id={} name={}", plan.getId(), plan.getName());
        return PlanResponse.from(plan);
    }
}

