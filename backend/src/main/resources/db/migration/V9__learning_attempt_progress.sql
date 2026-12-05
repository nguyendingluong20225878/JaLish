-- E3 practice attempts (ADR 0006 2A/3A). Additive only: no demo_* data is read or copied.
-- Progress is keyed by the Auth user and logical unit. A committed row always has version >= 1;
-- the service may insert a version-0 row inside the attempt transaction only to take the row lock.
CREATE TABLE learning_progress (
  user_id uuid NOT NULL REFERENCES app_users(id),
  unit_id uuid NOT NULL REFERENCES learning_units(id),
  state text NOT NULL CHECK (state IN ('not_started','in_progress')),
  version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
  last_attempt_id uuid,
  updated_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id,unit_id),
  CHECK ((state = 'not_started') = (version = 0))
);

CREATE TABLE learning_attempts (
  id uuid PRIMARY KEY,
  user_id uuid NOT NULL REFERENCES app_users(id),
  attempt_id uuid NOT NULL,
  request_hash text NOT NULL CHECK (request_hash ~ '^[0-9a-f]{64}$'),
  assessment_kind text NOT NULL DEFAULT 'practice' CHECK (assessment_kind = 'practice'),
  unit_id uuid NOT NULL REFERENCES learning_units(id),
  activity_id uuid NOT NULL REFERENCES learning_activities(id),
  unit_revision_id uuid NOT NULL REFERENCES learning_unit_revisions(id),
  activity_revision_id uuid NOT NULL REFERENCES learning_activity_revisions(id),
  pair_revision_id uuid NOT NULL REFERENCES pair_revisions(id),
  base_version bigint NOT NULL CHECK (base_version >= 0),
  result_version bigint NOT NULL CHECK (result_version = base_version + 1),
  progress_state text NOT NULL CHECK (progress_state = 'in_progress'),
  submitted_at timestamptz NOT NULL DEFAULT now(),
  -- attemptId is an idempotency key per learner, never a global identifier.
  UNIQUE (user_id,attempt_id),
  -- Last line of defence for 2A: two new attempts cannot both commit the same progress step.
  UNIQUE (user_id,unit_id,result_version)
);

CREATE TABLE learning_attempt_answers (
  attempt_row_id uuid PRIMARY KEY REFERENCES learning_attempts(id),
  activity_revision_id uuid NOT NULL REFERENCES learning_activity_revisions(id),
  selected_option_id uuid NOT NULL REFERENCES learning_activity_options(id),
  correct_option_id uuid NOT NULL REFERENCES learning_activity_options(id),
  is_correct boolean NOT NULL,
  explanation_en text NOT NULL CHECK (length(trim(explanation_en)) > 0),
  CHECK (is_correct = (selected_option_id = correct_option_id))
);

CREATE FUNCTION guard_learning_attempt_snapshot() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF TG_OP <> 'INSERT' THEN
    RAISE EXCEPTION 'committed learning attempts are immutable audit records' USING ERRCODE='23514';
  END IF;
  IF TG_TABLE_NAME = 'learning_attempts' THEN
    IF NOT EXISTS (
      SELECT 1 FROM learning_activity_revisions a
      JOIN learning_unit_revisions u ON u.id=a.unit_revision_id
      WHERE a.id=NEW.activity_revision_id AND a.unit_revision_id=NEW.unit_revision_id
        AND a.activity_id=NEW.activity_id AND a.pair_revision_id=NEW.pair_revision_id
        AND u.unit_id=NEW.unit_id AND a.status='published' AND u.status='published') THEN
      RAISE EXCEPTION 'attempt must reference one published unit/activity/pair snapshot' USING ERRCODE='23514';
    END IF;
  ELSE
    IF NOT EXISTS (
         SELECT 1 FROM learning_attempts t WHERE t.id=NEW.attempt_row_id
           AND t.activity_revision_id=NEW.activity_revision_id)
       OR NOT EXISTS (
         SELECT 1 FROM learning_activity_options o WHERE o.id=NEW.selected_option_id
           AND o.activity_revision_id=NEW.activity_revision_id)
       OR NOT EXISTS (
         SELECT 1 FROM learning_activity_options o WHERE o.id=NEW.correct_option_id
           AND o.activity_revision_id=NEW.activity_revision_id AND o.is_correct) THEN
      RAISE EXCEPTION 'attempt answer must belong to the graded activity revision' USING ERRCODE='23514';
    END IF;
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_learning_attempt_snapshot BEFORE INSERT OR UPDATE OR DELETE ON learning_attempts
  FOR EACH ROW EXECUTE FUNCTION guard_learning_attempt_snapshot();
CREATE TRIGGER trg_learning_attempt_answer_snapshot BEFORE INSERT OR UPDATE OR DELETE ON learning_attempt_answers
  FOR EACH ROW EXECUTE FUNCTION guard_learning_attempt_snapshot();
