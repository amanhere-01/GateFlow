CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ─────────────────────────────────────────────────────────────────────────────
-- route_configs
-- Each row is one backend route a tenant has registered.
-- The Gateway reads the active rows for a tenant from Redis and uses
-- route_path + target_url to forward /proxy/** requests.
-- ─────────────────────────────────────────────────────────────────────────────
CREATE TABLE route_configs
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid() PRIMARY KEY,

    tenant_id UUID NOT NULL,

    -- Human-readable label, e.g. "Payment API"
    name VARCHAR(255) NOT NULL,

    -- Path pattern the Gateway matches against, e.g. /payments/**
    -- Must be unique per tenant — two routes can't claim the same path.
    route_path VARCHAR(500) NOT NULL,

    -- Where GateFlow forwards the request, e.g. https://acme.com/api/payment
    target_url TEXT NOT NULL,

    -- When true, Gateway strips /proxy prefix before forwarding.
    -- e.g. /proxy/payments/charge  →  https://acme.com/api/payment/charge
    strip_prefix BOOLEAN NOT NULL DEFAULT TRUE,

    -- When false, Gateway skips ApiKeyAuthFilter for this route.
    -- Useful for public health-check endpoints.
    auth_required BOOLEAN NOT NULL DEFAULT TRUE,

    -- When false, Gateway skips RateLimitFilter for this route.
    rate_limited BOOLEAN NOT NULL DEFAULT TRUE,

    -- Soft delete — deactivated routes are excluded from the Redis cache.
    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Optimistic locking
    version INT NOT NULL DEFAULT 0,

    -- A tenant cannot register two routes to the same path
    CONSTRAINT uq_tenant_route_path UNIQUE (tenant_id, route_path)
);

-- ─────────────────────────────────────────────────────────────────────────────
-- Indexes
-- ─────────────────────────────────────────────────────────────────────────────
CREATE INDEX idx_route_configs_tenant_id        ON route_configs (tenant_id);
CREATE INDEX idx_route_configs_tenant_active    ON route_configs (tenant_id, active);
CREATE INDEX idx_route_configs_active           ON route_configs (active);

-- ─────────────────────────────────────────────────────────────────────────────
-- Auto-update updated_at on every row change
-- ─────────────────────────────────────────────────────────────────────────────
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_route_configs_updated_at
    BEFORE UPDATE ON route_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();