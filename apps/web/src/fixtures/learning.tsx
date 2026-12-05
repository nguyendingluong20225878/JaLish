import React from 'react';
import { createRoot } from 'react-dom/client';
import { Workspace } from '../Workspace';
import { authApi, AuthApiError } from '../features/auth/api';
import { learningUnitApi } from '../features/learning/api';
import type { LearningAttemptRequest, SelfIntroductionUnit } from '../features/learning/api';
import '../styles.css';
import '../theme-paper.css';

// Dev-only screen fixture for visual and keyboard checks. Mocked responses: no Auth, API or PostgreSQL.
// The text below is not reviewed learning content and never reaches the learner catalog.
if (!import.meta.env.DEV) throw new Error('Learner UI fixture is available only in Vite dev mode.');

const params = new URLSearchParams(location.search);
const load = params.get('load') ?? 'ok';
const submit = params.get('submit') ?? 'ack';
history.replaceState(null, '', '/learn?ui-fixture=1');

const unit: SelfIntroductionUnit = {
  unitId: 'fixture-unit', unitRevisionId: 'fixture-unit-revision', titleEn: 'Self-introduction (UI fixture)',
  objectiveEn: 'Fixture text for layout checks only: introduce yourself politely in Japanese.',
  activity: {
    activityId: 'fixture-activity', activityRevisionId: 'fixture-activity-revision', type: 'single_choice', schemaVersion: 1,
    prompt: 'Fixture prompt: choose the polite Japanese sentence for “I am a student.”',
    options: [{ id: 'fixture-right', text: '私は学生です。' }, { id: 'fixture-wrong', text: '私は先生です。' },
      { id: 'fixture-long', text: 'はじめまして、私はベトナムから来た大学生のグエンです。' }],
    pairRevisionId: 'fixture-pair-revision', attribution: [{ componentKey: 'prompt', text: 'UI fixture text, not reviewed content' }],
  },
  progress: { state: 'not_started', version: 0, persisted: false },
};
authApi.me = async () => ({ id: '00000000-0000-4000-8000-0000000000f1', email: 'fixture@example.invalid',
  knownLanguage: 'en', targetLanguage: 'ja', englishLevel: null, japaneseLevel: null, timezone: 'UTC',
  dailyGoalMinutes: 15, version: 1 });
learningUnitApi.selfIntroduction = async () => {
  if (load === '404') throw new AuthApiError('UNIT_UNAVAILABLE', 404);
  if (load === '401') throw new AuthApiError('UNAUTHORIZED', 401);
  if (load === '403') throw new AuthApiError('PROFILE_INCOMPLETE', 403);
  if (load === '503') throw new AuthApiError('DEPENDENCY_UNAVAILABLE', 503);
  return unit;
};
learningUnitApi.submitAttempt = async (_activity: string, request: LearningAttemptRequest) => {
  if (submit === 'hang') return new Promise(() => {});
  if (submit === 'lost') throw new TypeError('UI fixture: no ACK');
  if (submit === 'stale') throw new AuthApiError('STALE_PROGRESS', 409);
  if (submit === 'retired') throw new AuthApiError('CONTENT_RETIRED', 410);
  return { attemptId: request.attemptId, unitRevisionId: request.unitRevisionId, activityRevisionId: request.activityRevisionId,
    correct: request.selectedOptionId === 'fixture-right', correctOptionId: 'fixture-right',
    explanationEn: 'Fixture explanation: は marks the topic and です makes the sentence polite.',
    progress: { state: 'in_progress', version: request.baseVersion + 1 } };
};
globalThis.fetch = async () => { throw new Error('UI fixture blocks backend fetch'); };

createRoot(document.getElementById('root')!).render(<React.StrictMode>
  <aside style={{ padding: '8px 20px', background: 'var(--warning-soft)', color: 'var(--warning)', borderBottom: '1px solid var(--line)' }}>
    <strong>UI fixture — mocked responses, not Auth or server data</strong> · load={load} · submit={submit}
  </aside><Workspace /></React.StrictMode>);
