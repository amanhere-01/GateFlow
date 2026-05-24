package com.gateflow.routeservice.repository;

import com.gateflow.routeservice.entity.RouteConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RouteConfigRepository extends JpaRepository<RouteConfig, UUID> {
    /** All routes (active + inactive) for a tenant — used by list endpoint. */
    List<RouteConfig> findAllByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    /** Only active routes — used when rebuilding the Redis cache. */
    List<RouteConfig> findAllByTenantIdAndActiveTrueOrderByCreatedAtDesc(UUID tenantId);

    /** Single route scoped to tenant — prevents cross-tenant reads. */
    Optional<RouteConfig> findByIdAndTenantId(UUID id, UUID tenantId);

    /** Used to enforce the unique (tenant_id, route_path) constraint at service layer. */
    boolean existsByTenantIdAndRoutePath(UUID tenantId, String routePath);

    /** Used to enforce uniqueness on update — exclude the current row from the duplicate check so a tenant can PATCH a route without it conflicting with itself.*/
    boolean existsByTenantIdAndRoutePathAndIdNot(UUID tenantId, String routePath, UUID excludeId);

    /** Count total routes for a tenant — useful for dashboard stats. */
    long countByTenantId(UUID tenantId);

    /** Count active routes for a tenant. */
    long countByTenantIdAndActiveTrue(UUID tenantId);
}
