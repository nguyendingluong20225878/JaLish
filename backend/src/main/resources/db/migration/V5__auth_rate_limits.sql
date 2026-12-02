CREATE TABLE auth_rate_buckets (
  bucket_key bytea PRIMARY KEY,
  window_start timestamptz NOT NULL,
  attempts integer NOT NULL CHECK (attempts >= 0)
);
CREATE INDEX ix_auth_rate_buckets_window ON auth_rate_buckets(window_start);
