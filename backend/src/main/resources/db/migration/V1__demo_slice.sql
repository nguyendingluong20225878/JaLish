CREATE TABLE demo_learners (id uuid PRIMARY KEY, created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE demo_sessions (id uuid PRIMARY KEY, learner_id uuid NOT NULL REFERENCES demo_learners(id), created_at timestamptz NOT NULL DEFAULT now());
CREATE TABLE demo_profiles (
  learner_id uuid PRIMARY KEY REFERENCES demo_learners(id),
  known_language text NOT NULL CHECK (known_language IN ('en','ja')),
  target_language text NOT NULL CHECK (target_language IN ('en','ja') AND target_language <> known_language),
  known_level text NOT NULL, target_level text NOT NULL
);
CREATE TABLE demo_units (
  id uuid PRIMARY KEY, revision_id uuid NOT NULL UNIQUE, slug text NOT NULL UNIQUE,
  title_en text NOT NULL, objective_en text NOT NULL, status text NOT NULL CHECK (status = 'sample')
);
CREATE TABLE demo_senses (
  id uuid PRIMARY KEY, language_code text NOT NULL CHECK (language_code IN ('en','ja')),
  display_text text NOT NULL, definition_en text NOT NULL, reading_ja text,
  UNIQUE(id,language_code)
);
CREATE TABLE demo_pairs (
  id uuid PRIMARY KEY, revision_id uuid NOT NULL UNIQUE, unit_id uuid NOT NULL REFERENCES demo_units(id),
  en_sense_id uuid NOT NULL, en_language_code text NOT NULL DEFAULT 'en' CHECK (en_language_code='en'),
  ja_sense_id uuid NOT NULL, ja_language_code text NOT NULL DEFAULT 'ja' CHECK (ja_language_code='ja'),
  context_en text NOT NULL, context_ja text NOT NULL, status text NOT NULL CHECK (status = 'sample'),
  FOREIGN KEY (en_sense_id,en_language_code) REFERENCES demo_senses(id,language_code),
  FOREIGN KEY (ja_sense_id,ja_language_code) REFERENCES demo_senses(id,language_code)
);
CREATE TABLE demo_questions (
  id uuid PRIMARY KEY, unit_id uuid NOT NULL REFERENCES demo_units(id), pair_id uuid NOT NULL REFERENCES demo_pairs(id), prompt_en text NOT NULL,
  explanation_en text NOT NULL
);
CREATE TABLE demo_options (
  id uuid PRIMARY KEY, question_id uuid NOT NULL REFERENCES demo_questions(id),
  label text NOT NULL, position int NOT NULL, is_correct boolean NOT NULL,
  UNIQUE(question_id, position)
);
CREATE UNIQUE INDEX ux_demo_one_correct ON demo_options(question_id) WHERE is_correct;
CREATE TABLE demo_attempts (
  learner_id uuid NOT NULL REFERENCES demo_learners(id), attempt_id uuid NOT NULL,
  unit_revision_id uuid NOT NULL REFERENCES demo_units(revision_id),
  question_id uuid NOT NULL REFERENCES demo_questions(id), option_id uuid NOT NULL REFERENCES demo_options(id),
  request_hash text NOT NULL, correct boolean NOT NULL, created_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY(learner_id, attempt_id)
);
CREATE TABLE demo_schedules (
  learner_id uuid NOT NULL REFERENCES demo_learners(id), pair_id uuid NOT NULL REFERENCES demo_pairs(id),
  direction text NOT NULL CHECK (direction IN ('en_to_ja','ja_to_en')),
  due_at timestamptz NOT NULL, version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
  PRIMARY KEY(learner_id, pair_id, direction)
);
CREATE INDEX ix_demo_due ON demo_schedules(learner_id, direction, due_at);
CREATE TABLE demo_review_events (
  learner_id uuid NOT NULL REFERENCES demo_learners(id), event_id uuid NOT NULL,
  pair_id uuid NOT NULL REFERENCES demo_pairs(id), pair_revision_id uuid NOT NULL,
  direction text NOT NULL CHECK (direction IN ('en_to_ja','ja_to_en')),
  base_version bigint NOT NULL, rating int NOT NULL CHECK (rating BETWEEN 1 AND 4),
  request_hash text NOT NULL, result_version bigint NOT NULL, result_due_at timestamptz NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(), PRIMARY KEY(learner_id, event_id)
);

INSERT INTO demo_units VALUES
('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000011','self-introduction','Self-introduction','Introduce yourself with a name and a role using A は B です.','sample');
INSERT INTO demo_senses VALUES
('50000000-0000-4000-8000-000000000001','en','student','a person studying at a school',NULL),
('50000000-0000-4000-8000-000000000002','ja','学生','student in the context of school attendance','がくせい'),
('50000000-0000-4000-8000-000000000003','en','teacher','a person who teaches',NULL),
('50000000-0000-4000-8000-000000000004','ja','先生','teacher in a school context','せんせい');
INSERT INTO demo_pairs(id,revision_id,unit_id,en_sense_id,ja_sense_id,context_en,context_ja,status) VALUES
('20000000-0000-4000-8000-000000000001','20000000-0000-4000-8000-000000000011','10000000-0000-4000-8000-000000000001','50000000-0000-4000-8000-000000000001','50000000-0000-4000-8000-000000000002','I am a student.','私は学生です。','sample'),
('20000000-0000-4000-8000-000000000002','20000000-0000-4000-8000-000000000012','10000000-0000-4000-8000-000000000001','50000000-0000-4000-8000-000000000003','50000000-0000-4000-8000-000000000004','I am a teacher.','私は先生です。','sample');
INSERT INTO demo_questions VALUES
('30000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000001','20000000-0000-4000-8000-000000000001','Choose the Japanese sentence for “I am a student.”','学生 means a student in this context. です makes the statement polite.');
INSERT INTO demo_options VALUES
('40000000-0000-4000-8000-000000000001','30000000-0000-4000-8000-000000000001','私は学生です。',1,true),
('40000000-0000-4000-8000-000000000002','30000000-0000-4000-8000-000000000001','私は先生です。',2,false),
('40000000-0000-4000-8000-000000000003','30000000-0000-4000-8000-000000000001','学生は私です。',3,false);
