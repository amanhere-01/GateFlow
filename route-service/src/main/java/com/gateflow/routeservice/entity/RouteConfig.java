package com.gateflow.routeservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "route_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    /** Human-readable label, e.g. "Payment API". */
    @Column(nullable = false, length = 255)
    private String name;

    /**
     * Path pattern the Gateway matches, e.g. {@code /payments/**}.
     * Unique per tenant — enforced by DB constraint uq_tenant_route_path.
     */
    @Column(name = "route_path", nullable = false, length = 500)
    private String routePath;

    /**
     * Upstream URL GateFlow forwards to, e.g. {@code https://acme.com/api/payment}.
     * No trailing slash — Gateway appends the matched sub-path.
     */
    @Column(name = "target_url", nullable = false, columnDefinition = "TEXT")
    private String targetUrl;

    /**
     * When {@code true}, Gateway strips the {@code /proxy} prefix before forwarding.
     * Example: {@code /proxy/payments/charge → https://acme.com/api/payment/charge}
     */
    @Column(name = "strip_prefix", nullable = false)
    @Builder.Default
    private boolean stripPrefix = true;

    /**
     * When {@code false}, Gateway bypasses ApiKeyAuthFilter for this route.
     * Useful for public endpoints like health checks.
     */
    @Column(name = "auth_required", nullable = false)
    @Builder.Default
    private boolean authRequired = true;

    /**
     * When {@code false}, Gateway bypasses RateLimitFilter for this route.
     */
    @Column(name = "rate_limited", nullable = false)
    @Builder.Default
    private boolean rateLimited = true;

    /**
     * Soft delete — {@code false} means the route is paused/deactivated.
     * Deactivated routes are excluded from the Redis cache so Gateway stops routing to them immediately after cache invalidation.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Optimistic lock — prevents concurrent updates from silently overwriting each other when two dashboard sessions edit the same route.
     */
    @Version
    private int version;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }
}
