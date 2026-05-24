// TenantProfileResponse.java
package com.gateflow.authservice.dto;

import com.gateflow.authservice.entity.TenantStatus;

import java.time.Instant;
import java.util.UUID;

public record TenantProfileResponse(
        UUID id,
        String companyName,
        String email,
        TenantStatus status,
        Instant createdAt
) {}