CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =========================
-- PLANS TABLE
-- =========================

CREATE TABLE plans (
   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

   name VARCHAR(50) NOT NULL UNIQUE,

   display_name VARCHAR(100) NOT NULL,

   requests_per_minute INT NOT NULL,

   requests_per_hour INT NOT NULL,

   requests_per_day INT NOT NULL,

   requests_per_month INT NOT NULL,

   price_per_month NUMERIC(10,2) NOT NULL,

   algorithm VARCHAR(20) NOT NULL,

   overage_price_per_k NUMERIC(10,4),

   is_active BOOLEAN NOT NULL DEFAULT TRUE,

   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =========================
-- TENANT SUBSCRIPTIONS TABLE
-- =========================

CREATE TABLE tenant_subscriptions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

  tenant_id UUID NOT NULL UNIQUE,

  plan_id UUID NOT NULL,

  status VARCHAR(20) NOT NULL,

  billing_cycle_start DATE NOT NULL,

  billing_cycle_end DATE NOT NULL,

  upgraded_at TIMESTAMP NULL,

  cancelled_at TIMESTAMP NULL,

  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

  version INT NOT NULL DEFAULT 0,

  CONSTRAINT fk_subscription_plan
      FOREIGN KEY (plan_id)
          REFERENCES plans(id)
          ON DELETE RESTRICT
);

-- =========================
-- INDEXES
-- =========================

CREATE INDEX idx_tenant_subscriptions_tenant_id
    ON tenant_subscriptions(tenant_id);

CREATE INDEX idx_tenant_subscriptions_plan_id
    ON tenant_subscriptions(plan_id);

CREATE INDEX idx_plans_name
    ON plans(name);