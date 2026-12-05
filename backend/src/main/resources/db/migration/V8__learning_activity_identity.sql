CREATE TABLE learning_activities (
  id uuid PRIMARY KEY,
  unit_id uuid NOT NULL REFERENCES learning_units(id)
);

ALTER TABLE learning_activity_revisions ADD COLUMN activity_id uuid;

-- V7 had one activity revision per unit revision. Preserve each existing row as a
-- distinct logical activity when upgrading a database that already contains drafts.
INSERT INTO learning_activities(id,unit_id)
SELECT a.id,u.unit_id FROM learning_activity_revisions a
JOIN learning_unit_revisions u ON u.id=a.unit_revision_id;

UPDATE learning_activity_revisions SET activity_id=id WHERE activity_id IS NULL;
ALTER TABLE learning_activity_revisions ALTER COLUMN activity_id SET NOT NULL;
ALTER TABLE learning_activity_revisions ADD CONSTRAINT fk_learning_activity_revisions_activity
  FOREIGN KEY (activity_id) REFERENCES learning_activities(id);

CREATE FUNCTION guard_learning_activity_identity() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE owner_unit uuid;
BEGIN
  -- A PR #12 process may still create drafts during a rolling deploy or rollback.
  -- Give its old INSERT shape a stable identity without changing the revision ID.
  IF TG_OP='INSERT' AND NEW.activity_id IS NULL THEN
    SELECT unit_id INTO owner_unit FROM learning_unit_revisions WHERE id=NEW.unit_revision_id;
    INSERT INTO learning_activities(id,unit_id) VALUES (NEW.id,owner_unit);
    NEW.activity_id := NEW.id;
  END IF;
  IF NOT EXISTS (
    SELECT 1 FROM learning_activities a JOIN learning_unit_revisions r ON r.unit_id=a.unit_id
    WHERE a.id=NEW.activity_id AND r.id=NEW.unit_revision_id
  ) THEN
    RAISE EXCEPTION 'activity and unit revision must belong to the same unit' USING ERRCODE='23514';
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_learning_activity_identity
  BEFORE INSERT OR UPDATE OF activity_id,unit_revision_id ON learning_activity_revisions
  FOR EACH ROW EXECUTE FUNCTION guard_learning_activity_identity();
