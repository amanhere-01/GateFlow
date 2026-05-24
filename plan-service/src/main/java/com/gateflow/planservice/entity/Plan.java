package com.gateflow.planservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 50)
    private PlanName name;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "requests_per_minute", nullable = false)
    private Integer requestsPerMinute;

    @Column(name = "requests_per_hour", nullable = false)
    private Integer requestsPerHour;

    @Column(name = "requests_per_day", nullable = false)
    private Integer requestsPerDay;

    @Column(name = "requests_per_month", nullable = false)
    private Integer requestsPerMonth;

    @Column(name = "price_per_month", precision = 10, scale = 2, nullable = false)
    private BigDecimal pricePerMonth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RateLimitAlgorithm algorithm;

    @Column(name = "overage_price_per_k", precision = 10, scale = 4)
    private BigDecimal overagePricePerK;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }
}
