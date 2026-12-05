CREATE TABLE learning_units (
  id uuid PRIMARY KEY,
  slug text NOT NULL UNIQUE,
  current_revision_id uuid,
  archived_at timestamptz
);

CREATE TABLE learning_unit_revisions (
  id uuid PRIMARY KEY,
  unit_id uuid NOT NULL REFERENCES learning_units(id),
  revision_no integer NOT NULL CHECK (revision_no > 0),
  title_en text NOT NULL CHECK (length(trim(title_en)) > 0),
  objective_en text NOT NULL CHECK (length(trim(objective_en)) > 0),
  status text NOT NULL DEFAULT 'draft' CHECK (status IN ('draft','in_review','approved','published')),
  created_by uuid NOT NULL REFERENCES app_users(id),
  reviewed_by uuid REFERENCES app_users(id),
  rights_confirmed boolean NOT NULL DEFAULT false,
  published_at timestamptz,
  version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
  UNIQUE (unit_id,revision_no),
  CHECK (created_by IS DISTINCT FROM reviewed_by),
  CHECK (status <> 'published' OR (reviewed_by IS NOT NULL AND rights_confirmed AND published_at IS NOT NULL))
);
ALTER TABLE learning_units ADD CONSTRAINT fk_learning_units_current_revision
  FOREIGN KEY (current_revision_id) REFERENCES learning_unit_revisions(id);

CREATE TABLE learning_activity_revisions (
  id uuid PRIMARY KEY,
  unit_revision_id uuid NOT NULL UNIQUE REFERENCES learning_unit_revisions(id),
  pair_revision_id uuid NOT NULL REFERENCES pair_revisions(id),
  activity_type text NOT NULL CHECK (activity_type = 'single_choice'),
  prompt_en text NOT NULL CHECK (length(trim(prompt_en)) > 0),
  explanation_en text NOT NULL CHECK (length(trim(explanation_en)) > 0),
  status text NOT NULL DEFAULT 'draft' CHECK (status IN ('draft','in_review','approved','published')),
  created_by uuid NOT NULL REFERENCES app_users(id),
  reviewed_by uuid REFERENCES app_users(id),
  published_at timestamptz,
  version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
  CHECK (created_by IS DISTINCT FROM reviewed_by),
  CHECK (status <> 'published' OR (reviewed_by IS NOT NULL AND published_at IS NOT NULL))
);

CREATE TABLE learning_activity_options (
  id uuid PRIMARY KEY,
  activity_revision_id uuid NOT NULL REFERENCES learning_activity_revisions(id),
  display_order integer NOT NULL CHECK (display_order >= 0),
  option_text text NOT NULL CHECK (length(trim(option_text)) > 0),
  is_correct boolean NOT NULL,
  UNIQUE (activity_revision_id,display_order)
);

CREATE TABLE learning_component_provenance (
  id uuid PRIMARY KEY,
  unit_revision_id uuid NOT NULL REFERENCES learning_unit_revisions(id),
  component_key text NOT NULL,
  author_name text NOT NULL CHECK (length(trim(author_name)) > 0),
  source_kind text NOT NULL CHECK (source_kind = 'original'),
  reference_note text NOT NULL CHECK (length(trim(reference_note)) > 0),
  rights_basis text NOT NULL CHECK (length(trim(rights_basis)) > 0),
  license_code text NOT NULL CHECK (length(trim(license_code)) > 0),
  attribution text NOT NULL CHECK (length(trim(attribution)) > 0),
  UNIQUE (unit_revision_id,component_key)
);

CREATE FUNCTION guard_learning_unit_revision() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF TG_OP = 'DELETE' THEN
    IF OLD.status IN ('approved','published') THEN
      RAISE EXCEPTION 'approved learning unit revision is immutable' USING ERRCODE='23514';
    END IF;
    RETURN OLD;
  END IF;
  IF OLD.status = 'published' THEN
    RAISE EXCEPTION 'published learning unit revision is immutable' USING ERRCODE='23514';
  END IF;
  IF OLD.status = 'approved' AND
     ((to_jsonb(NEW) - 'status' - 'published_at' - 'version') IS DISTINCT FROM
      (to_jsonb(OLD) - 'status' - 'published_at' - 'version') OR NEW.status <> 'published') THEN
    RAISE EXCEPTION 'approved learning unit revision is immutable' USING ERRCODE='23514';
  END IF;
  IF NEW.status = 'approved' AND OLD.status IS DISTINCT FROM 'approved' THEN
    IF OLD.status <> 'in_review' OR NEW.reviewed_by IS NULL OR NEW.reviewed_by = NEW.created_by
       OR (to_jsonb(NEW) - 'status' - 'reviewed_by' - 'rights_confirmed' - 'version') IS DISTINCT FROM
          (to_jsonb(OLD) - 'status' - 'reviewed_by' - 'rights_confirmed' - 'version')
       OR NOT NEW.rights_confirmed OR NOT EXISTS (
         SELECT 1 FROM learning_activity_revisions a WHERE a.unit_revision_id=NEW.id
           AND a.status='approved' AND a.reviewed_by=NEW.reviewed_by) THEN
      RAISE EXCEPTION 'unit approval requires independent review, rights and approved activity' USING ERRCODE='23514';
    END IF;
  END IF;
  IF NEW.status = 'published' THEN
    IF OLD.status <> 'approved' OR NEW.published_at IS NULL OR NOT EXISTS (
         SELECT 1 FROM learning_activity_revisions a WHERE a.unit_revision_id=NEW.id
           AND a.status='published' AND a.reviewed_by=NEW.reviewed_by) THEN
      RAISE EXCEPTION 'unit publication requires independently approved activity' USING ERRCODE='23514';
    END IF;
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_learning_unit_revision_guard BEFORE UPDATE OR DELETE ON learning_unit_revisions
  FOR EACH ROW EXECUTE FUNCTION guard_learning_unit_revision();

CREATE FUNCTION guard_learning_activity_revision() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE option_count integer; correct_count integer;
BEGIN
  IF TG_OP = 'DELETE' THEN
    IF OLD.status IN ('approved','published') THEN
      RAISE EXCEPTION 'approved learning activity is immutable' USING ERRCODE='23514';
    END IF;
    RETURN OLD;
  END IF;
  IF OLD.status = 'published' THEN
    RAISE EXCEPTION 'published learning activity is immutable' USING ERRCODE='23514';
  END IF;
  IF OLD.status = 'approved' AND
     ((to_jsonb(NEW) - 'status' - 'published_at' - 'version') IS DISTINCT FROM
      (to_jsonb(OLD) - 'status' - 'published_at' - 'version') OR NEW.status <> 'published') THEN
    RAISE EXCEPTION 'approved learning activity is immutable' USING ERRCODE='23514';
  END IF;
  IF NEW.status = 'approved' AND OLD.status IS DISTINCT FROM 'approved' THEN
    SELECT count(*),count(*) FILTER (WHERE is_correct) INTO option_count,correct_count
      FROM learning_activity_options WHERE activity_revision_id=NEW.id;
    IF OLD.status <> 'in_review' OR NEW.reviewed_by IS NULL OR NEW.reviewed_by=NEW.created_by
       OR (to_jsonb(NEW) - 'status' - 'reviewed_by' - 'version') IS DISTINCT FROM
          (to_jsonb(OLD) - 'status' - 'reviewed_by' - 'version')
       OR NOT EXISTS (SELECT 1 FROM pair_revisions p JOIN learning_pairs lp ON lp.id=p.pair_id
             WHERE p.id=NEW.pair_revision_id AND p.status='published' AND lp.archived_at IS NULL)
       OR option_count < 2 OR correct_count <> 1
       OR (SELECT count(*) FROM learning_component_provenance
             WHERE unit_revision_id=NEW.unit_revision_id) <> option_count+4
       OR EXISTS (SELECT 1 FROM (VALUES ('title'),('objective'),('prompt'),('explanation')) required(key)
            WHERE NOT EXISTS (SELECT 1 FROM learning_component_provenance p
              WHERE p.unit_revision_id=NEW.unit_revision_id AND p.component_key=required.key))
       OR EXISTS (SELECT 1 FROM learning_activity_options o
            WHERE o.activity_revision_id=NEW.id AND NOT EXISTS (
              SELECT 1 FROM learning_component_provenance p
              WHERE p.unit_revision_id=NEW.unit_revision_id AND p.component_key='option:'||o.id::text)) THEN
      RAISE EXCEPTION 'activity approval requires published pair, options and provenance' USING ERRCODE='23514';
    END IF;
  END IF;
  IF NEW.status = 'published' AND
     (OLD.status <> 'approved' OR NEW.published_at IS NULL OR NOT EXISTS (
       SELECT 1 FROM learning_unit_revisions u WHERE u.id=NEW.unit_revision_id
         AND u.status='approved' AND u.reviewed_by=NEW.reviewed_by)) THEN
    RAISE EXCEPTION 'activity publication requires approved unit' USING ERRCODE='23514';
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_learning_activity_revision_guard BEFORE UPDATE OR DELETE ON learning_activity_revisions
  FOR EACH ROW EXECUTE FUNCTION guard_learning_activity_revision();

CREATE FUNCTION guard_learning_component() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE owner_revision uuid; owner_status text; activity_status text;
BEGIN
  IF TG_OP <> 'INSERT' THEN
    IF TG_TABLE_NAME='learning_activity_options' THEN
      SELECT unit_revision_id,status INTO owner_revision,activity_status FROM learning_activity_revisions
        WHERE id=OLD.activity_revision_id;
    ELSE
      owner_revision=OLD.unit_revision_id;
      SELECT status INTO activity_status FROM learning_activity_revisions WHERE unit_revision_id=owner_revision;
    END IF;
    SELECT status INTO owner_status FROM learning_unit_revisions WHERE id=owner_revision;
    IF owner_status IN ('approved','published') OR activity_status IN ('approved','published') THEN
      RAISE EXCEPTION 'approved learning content is immutable' USING ERRCODE='23514';
    END IF;
  END IF;
  IF TG_OP <> 'DELETE' THEN
    IF TG_TABLE_NAME='learning_activity_options' THEN
      SELECT unit_revision_id,status INTO owner_revision,activity_status FROM learning_activity_revisions
        WHERE id=NEW.activity_revision_id;
    ELSE
      owner_revision=NEW.unit_revision_id;
      SELECT status INTO activity_status FROM learning_activity_revisions WHERE unit_revision_id=owner_revision;
    END IF;
    SELECT status INTO owner_status FROM learning_unit_revisions WHERE id=owner_revision;
    IF owner_status IN ('approved','published') OR activity_status IN ('approved','published') THEN
      RAISE EXCEPTION 'approved learning content is immutable' USING ERRCODE='23514';
    END IF;
  END IF;
  IF TG_OP='DELETE' THEN RETURN OLD; END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_learning_options_guard BEFORE INSERT OR UPDATE OR DELETE ON learning_activity_options
  FOR EACH ROW EXECUTE FUNCTION guard_learning_component();
CREATE TRIGGER trg_learning_provenance_guard BEFORE INSERT OR UPDATE OR DELETE ON learning_component_provenance
  FOR EACH ROW EXECUTE FUNCTION guard_learning_component();

CREATE FUNCTION guard_current_learning_revision() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF NEW.current_revision_id IS NOT NULL AND NOT EXISTS (
    SELECT 1 FROM learning_unit_revisions u JOIN learning_activity_revisions a ON a.unit_revision_id=u.id
    WHERE u.id=NEW.current_revision_id AND u.unit_id=NEW.id AND u.status='published' AND a.status='published') THEN
    RAISE EXCEPTION 'current learning revision must be published for this unit' USING ERRCODE='23514';
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_current_learning_revision BEFORE INSERT OR UPDATE OF current_revision_id ON learning_units
  FOR EACH ROW EXECUTE FUNCTION guard_current_learning_revision();
