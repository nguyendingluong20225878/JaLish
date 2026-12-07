import { authApi } from '../auth/api';

export type LearningProgress =
  // Nothing committed yet: version 0 is the baseVersion for the first attempt, not a saved state.
  | { state: 'not_started'; version: 0; persisted: false }
  // Practice attempts were committed. This is not unit completion or mastery.
  | { state: 'in_progress'; version: number; persisted: true };

export type SelfIntroductionUnit = {
  unitId: string;
  unitRevisionId: string;
  titleEn: string;
  objectiveEn: string;
  activity: {
    activityId: string;
    activityRevisionId: string;
    type: 'single_choice';
    schemaVersion: 1;
    prompt: string;
    options: { id: string; text: string }[];
    pairRevisionId: string;
    attribution: { componentKey: string; text: string }[];
  };
  progress: LearningProgress;
};

/** No user field: the learner is always the signed-in Auth principal. */
export type LearningAttemptRequest = {
  /** UUID v4 created once per attempt; reuse it only to retry the same payload after an unknown outcome. */
  attemptId: string;
  unitRevisionId: string;
  activityRevisionId: string;
  pairRevisionId: string;
  selectedOptionId: string;
  baseVersion: number;
};

/** Returned only after the server committed the attempt; show "saved" only once this arrives. */
export type LearningAttemptResult = {
  attemptId: string;
  unitRevisionId: string;
  activityRevisionId: string;
  correct: boolean;
  correctOptionId: string;
  explanationEn: string;
  progress: { state: 'in_progress'; version: number };
};

/**
 * Error codes of the attempt endpoint; the body shape is `{ code, message, requestId }`.
 * Recovery: 503 or no response → retry with the SAME attemptId and payload. 409 STALE_PROGRESS,
 * 409 IDEMPOTENCY_KEY_REUSED and 410 CONTENT_RETIRED → reload the unit with GET, then let the learner
 * answer again under a new attemptId; never resend the old answer automatically.
 */
export type LearningAttemptErrorCode =
  | 'INVALID_JSON' | 'INVALID_ATTEMPT' | 'INVALID_OPTION' | 'UNAUTHORIZED' | 'FORBIDDEN'
  | 'PROFILE_INCOMPLETE' | 'DIRECTION_UNAVAILABLE' | 'UNIT_UNAVAILABLE' | 'ACTIVITY_UNAVAILABLE'
  | 'STALE_PROGRESS' | 'IDEMPOTENCY_KEY_REUSED' | 'CONTENT_RETIRED' | 'DEPENDENCY_UNAVAILABLE';

export const learningUnitApi = {
  selfIntroduction: () => authApi.authenticated<SelfIntroductionUnit>('/learning/units/self-introduction'),
  submitAttempt: (activityId: string, attempt: LearningAttemptRequest) =>
    authApi.authenticated<LearningAttemptResult>(
      `/learning/activities/${encodeURIComponent(activityId)}/attempts`, 'POST', attempt),
};
