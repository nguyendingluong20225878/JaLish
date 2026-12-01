CREATE FUNCTION guard_pair_approval() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE confirmed_by uuid;
BEGIN
  IF (to_jsonb(NEW) - 'status' - 'reviewed_by' - 'version') IS DISTINCT FROM
     (to_jsonb(OLD) - 'status' - 'reviewed_by' - 'version') THEN
    RAISE EXCEPTION 'content cannot change during approval' USING ERRCODE='23514';
  END IF;
  SELECT rights_confirmed_by INTO confirmed_by FROM content_sources WHERE id=NEW.source_id;
  IF confirmed_by IS NULL OR NOT EXISTS (SELECT 1 FROM example_pairs WHERE pair_revision_id=NEW.id) THEN
    RAISE EXCEPTION 'approval requires confirmed rights and an example' USING ERRCODE='23514';
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_pair_approval_guard BEFORE UPDATE ON pair_revisions
  FOR EACH ROW WHEN (OLD.status='in_review' AND NEW.status='approved')
  EXECUTE FUNCTION guard_pair_approval();
