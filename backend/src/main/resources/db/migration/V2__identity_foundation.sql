CREATE TABLE app_users (
  id uuid PRIMARY KEY,
  normalized_email text NOT NULL UNIQUE,
  password_hash text NOT NULL,
  email_confirmed boolean NOT NULL DEFAULT false,
  created_at timestamptz NOT NULL DEFAULT now(),
  disabled_at timestamptz,
  CHECK (normalized_email = lower(normalized_email)),
  CHECK (length(normalized_email) BETWEEN 3 AND 320)
);

CREATE TABLE user_roles (
  user_id uuid NOT NULL REFERENCES app_users(id),
  role text NOT NULL CHECK (role IN ('learner','editor','publisher','admin')),
  granted_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, role)
);

CREATE TABLE user_profiles (
  user_id uuid PRIMARY KEY REFERENCES app_users(id),
  known_language text,
  target_language text,
  english_level text,
  japanese_level text,
  timezone text,
  daily_goal_minutes integer,
  onboarding_completed_at timestamptz,
  version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
  CHECK (known_language IS NULL OR known_language IN ('en','ja')),
  CHECK (target_language IS NULL OR target_language IN ('en','ja')),
  CHECK (known_language IS NULL OR target_language IS NULL OR known_language <> target_language),
  CHECK (daily_goal_minutes IS NULL OR daily_goal_minutes BETWEEN 5 AND 120),
  CHECK (onboarding_completed_at IS NULL OR
    (known_language IS NOT NULL AND target_language IS NOT NULL AND timezone IS NOT NULL AND daily_goal_minutes IS NOT NULL))
);

CREATE TABLE account_tokens (
  id uuid PRIMARY KEY,
  user_id uuid NOT NULL REFERENCES app_users(id),
  purpose text NOT NULL CHECK (purpose IN ('verify_email','reset_password')),
  token_hash bytea NOT NULL UNIQUE,
  issued_at timestamptz NOT NULL,
  expires_at timestamptz NOT NULL,
  consumed_at timestamptz,
  CHECK (expires_at > issued_at)
);
CREATE INDEX ix_account_tokens_user_purpose ON account_tokens(user_id, purpose);

CREATE TABLE refresh_sessions (
  id uuid PRIMARY KEY,
  user_id uuid NOT NULL REFERENCES app_users(id),
  family_id uuid NOT NULL,
  token_hash bytea NOT NULL UNIQUE,
  issued_at timestamptz NOT NULL,
  expires_at timestamptz NOT NULL,
  consumed_at timestamptz,
  revoked_at timestamptz,
  device_label text,
  CHECK (expires_at > issued_at)
);
CREATE INDEX ix_refresh_sessions_user_family ON refresh_sessions(user_id, family_id);

CREATE TABLE outbox_messages (
  id uuid PRIMARY KEY,
  type text NOT NULL,
  payload jsonb NOT NULL,
  available_at timestamptz NOT NULL DEFAULT now(),
  attempts integer NOT NULL DEFAULT 0 CHECK (attempts >= 0),
  processed_at timestamptz
);
CREATE INDEX ix_outbox_due ON outbox_messages(available_at) WHERE processed_at IS NULL;
