package com.gateflow.planservice.repository;

import com.gateflow.planservice.entity.Plan;
import com.gateflow.planservice.entity.PlanName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlanRepository extends JpaRepository<Plan, UUID> {
    Optional<Plan> findByName(PlanName name);
    Optional<Plan> findByIdAndIsActiveTrue(UUID id);
}
