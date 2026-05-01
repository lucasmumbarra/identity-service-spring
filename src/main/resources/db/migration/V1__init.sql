CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS role (
  id          BIGSERIAL PRIMARY KEY,
  uuid        UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
  name        TEXT NOT NULL UNIQUE,
  description TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS company (
  id                          BIGSERIAL PRIMARY KEY,
  uuid                        UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
  company_id                  TEXT NOT NULL UNIQUE,
  name                        TEXT NOT NULL,
  company_registration_number TEXT NOT NULL,
  created_at                  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at                  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS "user" (
  id                               BIGSERIAL PRIMARY KEY,
  uuid                             UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
  company_id                       TEXT,
  first_name                       TEXT NOT NULL,
  last_name                        TEXT NOT NULL,
  email                            TEXT NOT NULL UNIQUE,
  password                         TEXT NOT NULL,
  person_registration_number       TEXT,
  person_registration_number_hash  TEXT,
  created_at                       TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at                       TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT fk_user_company_business_id
    FOREIGN KEY (company_id) REFERENCES company(company_id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_user_company_id ON "user"(company_id);
CREATE INDEX IF NOT EXISTS idx_user_prn_hash ON "user"(person_registration_number_hash);

CREATE TABLE IF NOT EXISTS user_role (
  id         BIGSERIAL PRIMARY KEY,
  uuid       UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
  user_id    BIGINT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
  role_id    BIGINT NOT NULL REFERENCES role(id) ON DELETE CASCADE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_user_role UNIQUE (user_id, role_id)
);

CREATE INDEX IF NOT EXISTS idx_user_role_role_id ON user_role(role_id);

CREATE TABLE IF NOT EXISTS user_company (
  id         BIGSERIAL PRIMARY KEY,
  uuid       UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
  user_id    BIGINT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
  company_id BIGINT NOT NULL REFERENCES company(id) ON DELETE CASCADE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT uq_user_company UNIQUE (user_id, company_id)
);

CREATE INDEX IF NOT EXISTS idx_user_company_company_id ON user_company(company_id);

CREATE TABLE IF NOT EXISTS teacher (
  id         BIGSERIAL PRIMARY KEY,
  uuid       UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
  user_id    BIGINT NOT NULL UNIQUE REFERENCES "user"(id) ON DELETE CASCADE,
  subject    TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

