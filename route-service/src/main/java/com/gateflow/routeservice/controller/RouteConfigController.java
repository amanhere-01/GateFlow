package com.gateflow.routeservice.controller;

import com.gateflow.routeservice.dto.CreateRouteRequest;
import com.gateflow.routeservice.dto.RouteConfigResponse;
import com.gateflow.routeservice.dto.UpdateRouteRequest;
import com.gateflow.routeservice.service.RouteConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Route management endpoints.
 *
 * <p>All routes require JWT (enforced at the gateway). The gateway injects
 * {@code X-Tenant-Id} into every request after validating the JWT — this
 * controller reads that header to scope every DB operation to the correct
 * tenant. No service ever touches another tenant's data.
 */

@RestController
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteConfigController {

    private final RouteConfigService routeService;

    /**
     * Register a new backend route.
     *
     * <p>Example: POST /routes with body:
     * <pre>
     * {
     *   "name": "Payment API",
     *   "routePath": "/payments/**",
     *   "targetUrl": "https://acme.com/api/payment",
     *   "stripPrefix": true,
     *   "authRequired": true,
     *   "rateLimited": true
     * }
     * </pre>
     * After this, consumers call {@code /proxy/payments/**} and GateFlow
     * forwards to {@code https://acme.com/api/payment/**}.
     */
    @PostMapping
    public ResponseEntity<RouteConfigResponse> createRoute(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @Valid @RequestBody CreateRouteRequest request) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        RouteConfigResponse created = routeService.createRoute(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * List all routes (active + inactive) for the tenant.
     * Dashboard shows this full list with activation toggles.
     */
    @GetMapping
    public ResponseEntity<List<RouteConfigResponse>> listRoutes(
            @RequestHeader("X-Tenant-Id") String tenantIdStr) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        return ResponseEntity.ok(routeService.listRoutes(tenantId));
    }

    /**
     * Get a single route by ID.
     * Returns 404 if the route doesn't exist OR belongs to a different tenant.
     */
    @GetMapping("/{routeId}")
    public ResponseEntity<RouteConfigResponse> getRoute(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @PathVariable UUID routeId) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        return ResponseEntity.ok(routeService.getRoute(tenantId, routeId));
    }

    /**
     * Update route fields — patch semantics, only non-null fields applied.
     *
     * <p>Note: {@code routePath} is intentionally immutable after creation.
     * Changing the path would break existing consumers who have the old URL
     * hardcoded. Delete and recreate instead.
     */
    @PatchMapping("/{routeId}")
    public ResponseEntity<RouteConfigResponse> updateRoute(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @PathVariable UUID routeId,
            @Valid @RequestBody UpdateRouteRequest request) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        return ResponseEntity.ok(routeService.updateRoute(tenantId, routeId, request));
    }

    /**
     * Permanently delete a route.
     * The Redis cache is evicted immediately — Gateway stops routing to this
     * path within milliseconds (no need to wait for 60s TTL).
     */
    @DeleteMapping("/{routeId}")
    public ResponseEntity<Void> deleteRoute(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @PathVariable UUID routeId) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        routeService.deleteRoute(tenantId, routeId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Re-enable a previously deactivated route.
     * Redis cache is rebuilt — Gateway resumes routing to this path
     * on the next request after cache refresh.
     */
    @PostMapping("/{routeId}/activate")
    public ResponseEntity<RouteConfigResponse> activateRoute(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @PathVariable UUID routeId) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        return ResponseEntity.ok(routeService.activateRoute(tenantId, routeId));
    }

    /**
     * Pause a route without deleting it.
     * Evict + rebuild Redis cache immediately — Gateway stops routing
     * to this path within milliseconds. The route can be reactivated later.
     */
    @PostMapping("/{routeId}/deactivate")
    public ResponseEntity<RouteConfigResponse> deactivateRoute(
            @RequestHeader("X-Tenant-Id") String tenantIdStr,
            @PathVariable UUID routeId) {

        UUID tenantId = UUID.fromString(tenantIdStr);
        return ResponseEntity.ok(routeService.deactivateRoute(tenantId, routeId));
    }
}
