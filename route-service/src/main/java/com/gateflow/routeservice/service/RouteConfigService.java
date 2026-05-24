package com.gateflow.routeservice.service;

import com.gateflow.routeservice.dto.CreateRouteRequest;
import com.gateflow.routeservice.dto.RouteConfigResponse;
import com.gateflow.routeservice.dto.UpdateRouteRequest;
import com.gateflow.routeservice.entity.RouteConfig;
import com.gateflow.routeservice.exception.DuplicateRoutePathException;
import com.gateflow.routeservice.exception.RouteNotFoundException;
import com.gateflow.routeservice.repository.RouteConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouteConfigService{

    private final RouteConfigRepository routeRepo;
//    private final RouteCacheService cacheService;
//    private final RouteUpdatedProducer routeUpdatedProducer;

    @Value("${gateflow.gateway.base-url:https://gateway.gateflow.io}")
    private String gatewayBaseUrl;


    @Transactional
    public RouteConfigResponse createRoute(UUID tenantId, CreateRouteRequest req) {
        // Enforce unique (tenant_id, route_path) at service layer before hitting DB
        if (routeRepo.existsByTenantIdAndRoutePath(tenantId, req.getRoutePath())) {
            throw new DuplicateRoutePathException(
                    "Route path '" + req.getRoutePath() + "' is already registered for this tenant");
        }

        RouteConfig route = RouteConfig.builder()
                .tenantId(tenantId)
                .name(req.getName())
                .routePath(normalizeRoutePath(req.getRoutePath()))
                .targetUrl(normalizeTargetUrl(req.getTargetUrl()))
                .stripPrefix(req.isStripPrefix())
                .authRequired(req.isAuthRequired())
                .rateLimited(req.isRateLimited())
                .active(true)
                .build();

        route = routeRepo.save(route);

        // Immediately rebuild Redis cache — Gateway sees new route on next request
//        cacheService.refresh(tenantId);

        // Notify all Gateway instances to evict their stale cache
//        publishRouteUpdated(tenantId, route.getId(), "CREATE");

        log.info("Route created — tenantId={} routeId={} path={}",
                tenantId, route.getId(), route.getRoutePath());

        return RouteConfigResponse.from(route, gatewayBaseUrl);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<RouteConfigResponse> listRoutes(UUID tenantId) {
        // Always read from DB for the management API — Redis is for Gateway only.
        // This ensures the dashboard always shows the authoritative state.
        return routeRepo.findAllByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(r -> RouteConfigResponse.from(r, gatewayBaseUrl))
                .toList();
    }

    @Transactional(readOnly = true)
    public RouteConfigResponse getRoute(UUID tenantId, UUID routeId) {
        RouteConfig route = findOwnedRoute(tenantId, routeId);
        return RouteConfigResponse.from(route, gatewayBaseUrl);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public RouteConfigResponse updateRoute(UUID tenantId, UUID routeId, UpdateRouteRequest req) {
        RouteConfig route = findOwnedRoute(tenantId, routeId);

        if (req.getName() != null)         route.setName(req.getName());
        if (req.getTargetUrl() != null)    route.setTargetUrl(normalizeTargetUrl(req.getTargetUrl()));
        if (req.getStripPrefix() != null)  route.setStripPrefix(req.getStripPrefix());
        if (req.getAuthRequired() != null) route.setAuthRequired(req.getAuthRequired());
        if (req.getRateLimited() != null)  route.setRateLimited(req.getRateLimited());

        // routePath is intentionally NOT updatable — it would break consumers
        // who have the old path hardcoded. Force delete + recreate instead.

        route = routeRepo.save(route);

//        cacheService.refresh(tenantId);
//        publishRouteUpdated(tenantId, route.getId(), "UPDATE");

        log.info("Route updated — tenantId={} routeId={}", tenantId, routeId);
        return RouteConfigResponse.from(route, gatewayBaseUrl);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public void deleteRoute(UUID tenantId, UUID routeId) {
        RouteConfig route = findOwnedRoute(tenantId, routeId);

        routeRepo.delete(route);

        // Hard evict — this route must stop being served immediately
//        cacheService.evict(tenantId);
//        // Then rebuild from remaining active routes
//        cacheService.refresh(tenantId);

//        publishRouteUpdated(tenantId, routeId, "DELETE");

        log.info("Route deleted — tenantId={} routeId={}", tenantId, routeId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ACTIVATE / DEACTIVATE
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public RouteConfigResponse activateRoute(UUID tenantId, UUID routeId) {
        RouteConfig route = findOwnedRoute(tenantId, routeId);

        if (route.isActive()) {
            throw new IllegalStateException("Route is already active");
        }

        route.setActive(true);
        route = routeRepo.save(route);

//        cacheService.refresh(tenantId);
//        publishRouteUpdated(tenantId, route.getId(), "ACTIVATE");

        log.info("Route activated — tenantId={} routeId={}", tenantId, routeId);
        return RouteConfigResponse.from(route, gatewayBaseUrl);
    }

    @Transactional
    public RouteConfigResponse deactivateRoute(UUID tenantId, UUID routeId) {
        RouteConfig route = findOwnedRoute(tenantId, routeId);

        if (!route.isActive()) {
            throw new IllegalStateException("Route is already inactive");
        }

        route.setActive(false);
        route = routeRepo.save(route);

        // Evict first — Gateway must stop routing to this path immediately
//        cacheService.evict(tenantId);
//        // Rebuild from remaining active routes (this one excluded since active=false)
//        cacheService.refresh(tenantId);

//        publishRouteUpdated(tenantId, route.getId(), "DEACTIVATE");

        log.info("Route deactivated — tenantId={} routeId={}", tenantId, routeId);
        return RouteConfigResponse.from(route, gatewayBaseUrl);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // KAFKA consumer entry point
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Called when a {@code tenant.registered} Kafka event arrives.
     * Creates a placeholder route row so the tenant exists in route_db
     * before they register their first real route.
     *
     * <p>Idempotent — if any route already exists for this tenant
     * (duplicate event), we skip silently.
     */
    @Transactional
//    public void createPlaceholderForTenant(String tenantIdStr) {
//        UUID tenantId = UUID.fromString(tenantIdStr);
//
//        if (routeRepo.countByTenantId(tenantId) > 0) {
//            log.warn("createPlaceholderForTenant: routes already exist — tenantId={} (duplicate event)",
//                    tenantId);
//            return;
//        }
//
//        // We don't create a real route — just log the tenant's existence
//        // in route_db via a synthetic inactive placeholder so the service
//        // is aware of the tenant. Real routes are created by the tenant
//        // themselves through POST /routes.
//        //
//        // Rationale: a placeholder route with a dummy URL would be confusing
//        // and could accidentally be activated. Better to have no rows until
//        // the tenant explicitly registers a route.
//        log.info("Tenant registered — no placeholder route created (tenant registers own routes). tenantId={}",
//                tenantId);
//
//        // Warm the Redis cache with an empty array so the Gateway gets a
//        // fast cache hit (empty list) rather than calling route-service on
//        // every request for a new tenant who hasn't registered routes yet.
////        cacheService.refresh(tenantId);
//    }

    // ─────────────────────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Load a route and verify it belongs to the requesting tenant.
     * Throws {@link RouteNotFoundException} (404) if not found or wrong tenant —
     * intentionally the same exception for both cases to avoid leaking info
     * about other tenants' route IDs.
     */
    private RouteConfig findOwnedRoute(UUID tenantId, UUID routeId) {
        return routeRepo.findByIdAndTenantId(routeId, tenantId)
                .orElseThrow(() -> new RouteNotFoundException(
                        "Route not found: " + routeId));
    }

//    private void publishRouteUpdated(UUID tenantId, UUID routeId, String changeType) {
//        routeUpdatedProducer.publish(new RouteUpdatedEvent(
//                tenantId.toString(),
//                routeId.toString(),
//                changeType,
//                Instant.now().toEpochMilli()
//        ));
//    }

    /**
     * Ensure route paths always start with / and never end with one
     * (except for root "/").
     */
    private String normalizeRoutePath(String path) {
        if (!path.startsWith("/")) path = "/" + path;
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    /**
     * Strip trailing slash from target URLs to avoid double-slashes
     * when the Gateway appends the path suffix.
     * e.g. https://acme.com/api/  → https://acme.com/api
     */
    private String normalizeTargetUrl(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}