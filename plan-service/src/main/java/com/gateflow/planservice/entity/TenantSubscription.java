package com.gateflow.planservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "tenant_subscriptions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_tenant_subscription_tenant_id", columnNames = "tenant_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false, unique = true)
    private UUID tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionStatus status;

    @Column(name = "billing_cycle_start", nullable = false)
    private LocalDate billingCycleStart;

    @Column(name = "billing_cycle_end", nullable = false)
    private LocalDate billingCycleEnd;

    @Column(name = "upgraded_at")
    private Instant upgradedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Integer version;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();

        if (this.version == null) {
            this.version = 0;
        }
    }

}
