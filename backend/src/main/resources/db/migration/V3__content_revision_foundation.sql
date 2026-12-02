CREATE TABLE content_sources (
  id uuid PRIMARY KEY,
  kind text NOT NULL CHECK (kind IN ('original','external')),
  source_url text,
  author_name text NOT NULL,
  source_version text,
  license_code text NOT NULL,
  rights_confirmed_by uuid REFERENCES app_users(id),
  created_at timestamptz NOT NULL DEFAULT now(),
  CHECK (kind = 'original' OR source_url IS NOT NULL)
);

CREATE TABLE lexemes (
  id uuid PRIMARY KEY,
  language_code text NOT NULL CHECK (language_code IN ('en','ja')),
  lemma text NOT NULL,
  normalized_lemma text NOT NULL,
  part_of_speech text NOT NULL,
  UNIQUE (language_code, normalized_lemma, part_of_speech)
);
CREATE INDEX ix_lexemes_lookup ON lexemes(language_code, normalized_lemma);

CREATE TABLE senses (
  id uuid PRIMARY KEY,
  lexeme_id uuid NOT NULL REFERENCES lexemes(id),
  definition_en text NOT NULL,
  usage_note_en text,
  register text
);

CREATE TABLE learning_pairs (
  id uuid PRIMARY KEY,
  logical_key text NOT NULL UNIQUE,
  current_revision_id uuid,
  archived_at timestamptz
);

CREATE TABLE pair_revisions (
  id uuid PRIMARY KEY,
  pair_id uuid NOT NULL REFERENCES learning_pairs(id),
  revision_no integer NOT NULL CHECK (revision_no > 0),
  en_sense_id uuid NOT NULL REFERENCES senses(id),
  ja_sense_id uuid NOT NULL REFERENCES senses(id),
  display_en text NOT NULL,
  display_ja text NOT NULL,
  reading_ja text NOT NULL,
  definition_en text NOT NULL,
  usage_note_en text NOT NULL,
  context_en text NOT NULL,
  context_ja text NOT NULL,
  source_id uuid NOT NULL REFERENCES content_sources(id),
  source_url text,
  license_code text NOT NULL,
  status text NOT NULL DEFAULT 'draft' CHECK (status IN ('draft','in_review','approved','published')),
  created_by uuid NOT NULL REFERENCES app_users(id),
  reviewed_by uuid REFERENCES app_users(id),
  published_at timestamptz,
  version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
  UNIQUE (pair_id, revision_no),
  CHECK (created_by IS DISTINCT FROM reviewed_by),
  CHECK (status <> 'published' OR (reviewed_by IS NOT NULL AND published_at IS NOT NULL))
);
ALTER TABLE learning_pairs ADD CONSTRAINT fk_learning_pairs_current_revision
  FOREIGN KEY (current_revision_id) REFERENCES pair_revisions(id);

CREATE TABLE example_pairs (
  id uuid PRIMARY KEY,
  pair_revision_id uuid NOT NULL REFERENCES pair_revisions(id),
  english_sentence text NOT NULL,
  japanese_sentence text NOT NULL,
  japanese_reading text,
  note_en text
);

CREATE FUNCTION check_pair_revision_languages() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE en_language text; ja_language text;
BEGIN
  SELECT l.language_code INTO en_language FROM senses s JOIN lexemes l ON l.id=s.lexeme_id WHERE s.id=NEW.en_sense_id;
  SELECT l.language_code INTO ja_language FROM senses s JOIN lexemes l ON l.id=s.lexeme_id WHERE s.id=NEW.ja_sense_id;
  IF en_language IS DISTINCT FROM 'en' OR ja_language IS DISTINCT FROM 'ja' THEN
    RAISE EXCEPTION 'pair revision requires English and Japanese senses' USING ERRCODE='23514';
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_pair_revision_languages BEFORE INSERT OR UPDATE OF en_sense_id,ja_sense_id
  ON pair_revisions FOR EACH ROW EXECUTE FUNCTION check_pair_revision_languages();

CREATE FUNCTION guard_pair_revision() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE confirmed_by uuid;
BEGIN
  IF TG_OP = 'DELETE' THEN
    IF OLD.status = 'published' THEN RAISE EXCEPTION 'published revision is immutable' USING ERRCODE='23514'; END IF;
    RETURN OLD;
  END IF;
  IF OLD.status = 'published' THEN RAISE EXCEPTION 'published revision is immutable' USING ERRCODE='23514'; END IF;
  IF (OLD.status = 'draft' AND NEW.status NOT IN ('draft','in_review'))
     OR (OLD.status = 'in_review' AND NEW.status NOT IN ('in_review','approved','draft'))
     OR (OLD.status = 'approved' AND NEW.status NOT IN ('approved','published','draft')) THEN
    RAISE EXCEPTION 'invalid revision status transition' USING ERRCODE='23514';
  END IF;
  IF NEW.status = 'approved' AND (OLD.status <> 'in_review' OR NEW.reviewed_by IS NULL) THEN
    RAISE EXCEPTION 'approval requires review' USING ERRCODE='23514';
  END IF;
  IF OLD.status = 'approved' AND
    ROW(NEW.pair_id,NEW.revision_no,NEW.en_sense_id,NEW.ja_sense_id,NEW.display_en,
        NEW.display_ja,NEW.reading_ja,NEW.definition_en,NEW.usage_note_en,
        NEW.context_en,NEW.context_ja,NEW.source_id,NEW.source_url,NEW.license_code,NEW.created_by,NEW.reviewed_by)
    IS DISTINCT FROM
    ROW(OLD.pair_id,OLD.revision_no,OLD.en_sense_id,OLD.ja_sense_id,OLD.display_en,
        OLD.display_ja,OLD.reading_ja,OLD.definition_en,OLD.usage_note_en,
        OLD.context_en,OLD.context_ja,OLD.source_id,OLD.source_url,OLD.license_code,OLD.created_by,OLD.reviewed_by) THEN
    RAISE EXCEPTION 'approved content is immutable until returned to draft' USING ERRCODE='23514';
  END IF;
  IF NEW.status = 'published' THEN
    IF OLD.status <> 'approved' OR NEW.reviewed_by IS NULL OR NEW.reviewed_by = NEW.created_by
       OR NEW.published_at IS NULL THEN
      RAISE EXCEPTION 'publication requires independent approval' USING ERRCODE='23514';
    END IF;
    SELECT rights_confirmed_by INTO confirmed_by FROM content_sources WHERE id=NEW.source_id;
    IF confirmed_by IS NULL OR NOT EXISTS (SELECT 1 FROM example_pairs WHERE pair_revision_id=NEW.id) THEN
      RAISE EXCEPTION 'publication requires confirmed rights and an example' USING ERRCODE='23514';
    END IF;
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_pair_revision_guard BEFORE UPDATE OR DELETE ON pair_revisions
  FOR EACH ROW EXECUTE FUNCTION guard_pair_revision();

CREATE FUNCTION guard_published_example() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE revision_status text; old_revision_status text;
BEGIN
  IF TG_OP <> 'INSERT' THEN
    SELECT status INTO old_revision_status FROM pair_revisions WHERE id=OLD.pair_revision_id;
    IF old_revision_status IN ('approved','published') THEN
      RAISE EXCEPTION 'approved or published example is immutable' USING ERRCODE='23514';
    END IF;
  END IF;
  IF TG_OP <> 'DELETE' THEN
    SELECT status INTO revision_status FROM pair_revisions WHERE id=NEW.pair_revision_id;
    IF revision_status IN ('approved','published') THEN
      RAISE EXCEPTION 'approved or published example is immutable' USING ERRCODE='23514';
    END IF;
  END IF;
  IF TG_OP = 'DELETE' THEN RETURN OLD; END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_published_example_guard BEFORE INSERT OR UPDATE OR DELETE ON example_pairs
  FOR EACH ROW EXECUTE FUNCTION guard_published_example();

CREATE FUNCTION guard_approved_source() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
  IF EXISTS (SELECT 1 FROM pair_revisions WHERE source_id=OLD.id AND status IN ('approved','published')) THEN
    RAISE EXCEPTION 'source of approved content is immutable' USING ERRCODE='23514';
  END IF;
  IF TG_OP = 'DELETE' THEN RETURN OLD; END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_approved_source_guard BEFORE UPDATE OR DELETE ON content_sources
  FOR EACH ROW EXECUTE FUNCTION guard_approved_source();

CREATE FUNCTION guard_current_pair_revision() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE valid_revision boolean;
BEGIN
  IF NEW.current_revision_id IS NOT NULL THEN
    SELECT EXISTS (SELECT 1 FROM pair_revisions WHERE id=NEW.current_revision_id AND pair_id=NEW.id AND status='published')
      INTO valid_revision;
    IF NOT valid_revision THEN
      RAISE EXCEPTION 'current revision must be published for this pair' USING ERRCODE='23514';
    END IF;
  END IF;
  RETURN NEW;
END $$;
CREATE TRIGGER trg_current_pair_revision BEFORE INSERT OR UPDATE OF current_revision_id ON learning_pairs
  FOR EACH ROW EXECUTE FUNCTION guard_current_pair_revision();
