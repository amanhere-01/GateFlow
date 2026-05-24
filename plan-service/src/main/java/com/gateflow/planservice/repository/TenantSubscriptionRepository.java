package com.gateflow.planservice.repository;


import com.gateflow.planservice.entity.TenantSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface TenantSubscriptionRepository extends JpaRepository<TenantSubscription, UUID> {
    Optional<TenantSubscription> findByTenantId(UUID tenantId);

    @Query("SELECT ts FROM TenantSubscription ts JOIN FETCH ts.plan WHERE ts.tenantId = :tenantId")
    Optional<TenantSubscription> findByTenantIdWithPlan(UUID tenantId);

    boolean existsByTenantId(UUID tenantId);

}
