-- NOT VALID preserves legacy rows until they are audited; new writes are checked.
ALTER TABLE user_profiles
  ADD CONSTRAINT user_profiles_english_level_check
  CHECK (english_level IS NULL OR english_level IN ('A2','B1','B2','C1')) NOT VALID;

ALTER TABLE user_profiles
  ADD CONSTRAINT user_profiles_japanese_level_check
  CHECK (japanese_level IS NULL OR japanese_level IN ('N5','N4','N3','N2','N1')) NOT VALID;
