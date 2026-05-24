package com.gateflow.routeservice.dto;

import com.gateflow.routeservice.entity.RouteConfig;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class RouteConfigResponse {

    private UUID id;
    private UUID tenantId;
    private String name;
    private String routePath;
    private String targetUrl;
    private boolean stripPrefix;
    private boolean authRequired;
    private boolean rateLimited;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    private int version;

    /**
     * The full proxy URL a consumer would call to reach this route.
     * Example: https://gateway.gateflow.io/proxy/payments/**
     */
    private String proxyUrl;

    public static RouteConfigResponse from(RouteConfig r, String gatewayBaseUrl) {
        return RouteConfigResponse.builder()
                .id(r.getId())
                .tenantId(r.getTenantId())
                .name(r.getName())
                .routePath(r.getRoutePath())
                .targetUrl(r.getTargetUrl())
                .stripPrefix(r.isStripPrefix())
                .authRequired(r.isAuthRequired())
                .rateLimited(r.isRateLimited())
                .active(r.isActive())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .version(r.getVersion())
                .proxyUrl(gatewayBaseUrl + "/proxy" + r.getRoutePath())
                .build();
    }

    /** Overload used when gatewayBaseUrl is not configured. */
    public static RouteConfigResponse from(RouteConfig r) {
        return from(r, "");
    }
}
