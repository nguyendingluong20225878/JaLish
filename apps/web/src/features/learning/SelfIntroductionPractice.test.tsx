// Component behaviour tests with mocked API responses (fixtures). They do not exercise Auth,
// the Spring API or PostgreSQL; backend contract evidence lives in LearningAttemptPostgresTest.
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { SelfIntroductionPractice } from './SelfIntroductionPractice';
import { authApi, AuthApiError } from '../auth/api';
import { learningUnitApi } from './api';
import type { LearningAttemptRequest, LearningAttemptResult, SelfIntroductionUnit } from './api';
import { clearPendingAttempt, savePendingAttempt } from './pendingAttempt';
import type { Profile } from '../auth/types';

const profile: Profile = {
  id: '00000000-0000-4000-8000-0000000000a1', email: 'fixture-learner@example.invalid',
  knownLanguage: 'en', targetLanguage: 'ja', englishLevel: null, japaneseLevel: null,
  timezone: 'UTC', dailyGoalMinutes: 15, version: 1,
};
const unit = (version = 0): SelfIntroductionUnit => ({
  unitId: 'u-1', unitRevisionId: 'ur-1', titleEn: 'Self-introduction', objectiveEn: 'Introduce yourself in Japanese.',
  activity: {
    activityId: 'a-1', activityRevisionId: 'ar-1', type: 'single_choice', schemaVersion: 1,
    prompt: 'Choose the natural Japanese sentence for: I am a student.',
    options: [{ id: 'o-right', text: '私は学生です。' }, { id: 'o-wrong', text: '私は先生です。' }],
    pairRevisionId: 'pr-1', attribution: [{ componentKey: 'prompt', text: 'Fixture attribution' }],
  },
  progress: version === 0 ? { state: 'not_started', version: 0, persisted: false }
    : { state: 'in_progress', version, persisted: true },
});
const ack = (request: LearningAttemptRequest): LearningAttemptResult => ({
  attemptId: request.attemptId, unitRevisionId: request.unitRevisionId, activityRevisionId: request.activityRevisionId,
  correct: request.selectedOptionId === 'o-right', correctOptionId: 'o-right',
  explanationEn: 'Use は for the topic and です for a polite statement.',
  progress: { state: 'in_progress', version: request.baseVersion + 1 },
});
const stored = () => sessionStorage.getItem('jalish.learning.pendingAttempt');

beforeEach(() => { clearPendingAttempt(); vi.spyOn(authApi, 'me').mockResolvedValue(profile); });
afterEach(() => { cleanup(); vi.restoreAllMocks(); clearPendingAttempt(); });

async function openActivity() {
  render(<SelfIntroductionPractice />);
  fireEvent.click(await screen.findByRole('button', { name: 'Start practice' }));
  fireEvent.click(screen.getByRole('radio', { name: '私は先生です。' }));
}

test('404 shows a truthful unavailable state without any lesson content', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockRejectedValue(new AuthApiError('UNIT_UNAVAILABLE', 404));
  render(<SelfIntroductionPractice />);
  expect(await screen.findByRole('heading', { name: 'No reviewed unit yet' })).toBeTruthy();
  expect(screen.queryByRole('radio')).toBeNull();
  expect(document.body.textContent).not.toContain('私は');
});

test.each([
  [401, 'UNAUTHORIZED', 'Sign in to practise'],
  [403, 'PROFILE_INCOMPLETE', 'Your learning profile is needed'],
  [403, 'DIRECTION_UNAVAILABLE', 'Your learning profile is needed'],
  [503, 'DEPENDENCY_UNAVAILABLE', 'The unit could not be loaded'],
])('load error %i %s has its own state', async (status, code, heading) => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockRejectedValue(new AuthApiError(code, status));
  render(<SelfIntroductionPractice />);
  expect(await screen.findByRole('heading', { name: heading })).toBeTruthy();
});

test('answer, explanation and saved state appear only after the server ACK', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit());
  let resolve!: (value: LearningAttemptResult) => void;
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt').mockImplementation(() => new Promise(done => { resolve = done; }));
  await openActivity();
  expect(document.body.textContent).not.toMatch(/Correct answer|Use は/);
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));

  expect(await screen.findByRole('heading', { name: 'Saving your answer' })).toBeTruthy();
  expect(document.body.textContent).not.toMatch(/Correct answer|Use は|saved by the server/);
  for (const radio of screen.getAllByRole('radio')) expect((radio as HTMLInputElement).disabled).toBe(true);
  const request = submit.mock.calls[0][1];
  expect(request).toMatchObject({ unitRevisionId: 'ur-1', activityRevisionId: 'ar-1', pairRevisionId: 'pr-1',
    selectedOptionId: 'o-wrong', baseVersion: 0 });
  expect(request.attemptId).toMatch(/^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/);
  expect(stored()).toContain(request.attemptId);

  resolve(ack(request));
  expect(await screen.findByRole('heading', { name: 'Not quite' })).toBeTruthy();
  expect(document.body.textContent).toContain('Correct answer: 私は学生です。');
  const japaneseInExplanation = () => [...document.querySelectorAll('[lang="ja"]')].map(node => node.textContent);
  expect(japaneseInExplanation()).toEqual(expect.arrayContaining(['は', 'です']));
  expect(document.body.textContent).toContain('In progress');
  expect(document.body.textContent).toContain('not unit completion or mastery');
  expect(document.body.textContent).not.toMatch(/completed|mastered/i);
  expect(stored()).toBeNull();
  fireEvent.click(screen.getByRole('button', { name: 'Review this question' }));
  expect(await screen.findByRole('heading', { name: 'Review' })).toBeTruthy();
  expect(screen.getByText('Your answer', { exact: false })).toBeTruthy();
  expect(japaneseInExplanation()).toEqual(expect.arrayContaining(['は', 'です']));
});

test('lost ACK keeps the answer locked and retries the same attemptId and payload', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit(2));
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt')
    .mockRejectedValueOnce(new TypeError('Failed to fetch'))
    .mockRejectedValueOnce(new AuthApiError('DEPENDENCY_UNAVAILABLE', 503))
    .mockImplementationOnce(async (_activity, request) => ack(request));
  await openActivity();
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByRole('heading', { name: 'Not confirmed yet' })).toBeTruthy();
  expect(document.body.textContent).not.toMatch(/Correct answer|saved by the server/);
  for (const radio of screen.getAllByRole('radio')) expect((radio as HTMLInputElement).disabled).toBe(true);
  fireEvent.click(screen.getByRole('button', { name: 'Retry to check' }));
  expect(await screen.findByRole('heading', { name: 'Not confirmed yet' })).toBeTruthy();
  fireEvent.click(screen.getByRole('button', { name: 'Retry to check' }));
  expect(await screen.findByRole('heading', { name: 'Not quite' })).toBeTruthy();
  expect(submit).toHaveBeenCalledTimes(3);
  expect(submit.mock.calls[1][1]).toEqual(submit.mock.calls[0][1]);
  expect(submit.mock.calls[2][1]).toEqual(submit.mock.calls[0][1]);
  expect(submit.mock.calls[0][1].baseVersion).toBe(2);
  expect(stored()).toBeNull();
});

test('a reload restores the pending attempt after authentication and before an unavailable unit GET', async () => {
  let resolveProfile!: (value: Profile) => void;
  vi.mocked(authApi.me).mockImplementation(() => new Promise(done => { resolveProfile = done; }));
  const getUnit = vi.spyOn(learningUnitApi, 'selfIntroduction')
    .mockRejectedValue(new AuthApiError('UNIT_UNAVAILABLE', 404));
  const request: LearningAttemptRequest = { attemptId: '11111111-1111-4111-8111-111111111111', unitRevisionId: 'ur-1',
    activityRevisionId: 'ar-1', pairRevisionId: 'pr-1', selectedOptionId: 'o-right', baseVersion: 1 };
  savePendingAttempt({ schema: 1, userId: profile.id, activityId: 'a-1', prompt: unit().activity.prompt,
    options: unit().activity.options, request });
  let resolveAck!: (value: LearningAttemptResult) => void;
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt')
    .mockImplementation(() => new Promise(done => { resolveAck = done; }));
  render(<SelfIntroductionPractice />);
  expect(authApi.me).toHaveBeenCalled();
  expect(screen.queryByRole('radio')).toBeNull();
  expect(getUnit).not.toHaveBeenCalled();
  resolveProfile(profile);

  expect(await screen.findByRole('heading', { name: 'Not confirmed yet' })).toBeTruthy();
  const selected = screen.getByRole('radio', { name: '私は学生です。' }) as HTMLInputElement;
  expect(selected.checked).toBe(true);
  expect(selected.disabled).toBe(true);
  expect(document.body.textContent).not.toMatch(/Correct answer|Use は|saved by the server/);
  expect(getUnit).not.toHaveBeenCalled();
  expect(submit).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole('button', { name: 'Retry to check' }));
  expect(await screen.findByRole('heading', { name: 'Saving your answer' })).toBeTruthy();
  expect(submit.mock.calls[0]).toEqual(['a-1', request]);
  expect(document.body.textContent).not.toMatch(/Correct answer|Use は|saved by the server/);
  expect(stored()).toContain(request.attemptId);

  resolveAck(ack(request));
  expect(await screen.findByRole('heading', { name: 'Correct' })).toBeTruthy();
  expect(document.body.textContent).toContain('Correct answer: 私は学生です。');
  expect(getUnit).not.toHaveBeenCalled();
  expect(stored()).toBeNull();
});

test('a reload discards a different user’s pending attempt and loads the current unit', async () => {
  const getUnit = vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit(1));
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt');
  savePendingAttempt({
    schema: 1, userId: 'another-user', activityId: 'a-1', prompt: 'Another learner’s pending question',
    options: unit().activity.options,
    request: { attemptId: '11111111-1111-4111-8111-111111111111', unitRevisionId: 'ur-1',
      activityRevisionId: 'ar-1', pairRevisionId: 'pr-1', selectedOptionId: 'o-right', baseVersion: 1 },
  });
  render(<SelfIntroductionPractice />);
  expect(await screen.findByRole('button', { name: 'Start practice' })).toBeTruthy();
  expect(getUnit).toHaveBeenCalledTimes(1);
  expect(screen.queryByText('Another learner’s pending question')).toBeNull();
  expect(screen.queryByRole('button', { name: 'Retry to check' })).toBeNull();
  expect(submit).not.toHaveBeenCalled();
  expect(stored()).toBeNull();
});

test.each([
  [409, 'STALE_PROGRESS', 'Your progress changed'],
  [409, 'IDEMPOTENCY_KEY_REUSED', 'Your progress changed'],
  [410, 'CONTENT_RETIRED', 'This question has changed'],
  [400, 'INVALID_ATTEMPT', 'Your progress changed'],
  [404, 'ACTIVITY_UNAVAILABLE', 'Your progress changed'],
])('%i %s reloads the unit and asks for a new answer without resending the old one', async (status, code, heading) => {
  const load = vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValueOnce(unit(1)).mockResolvedValue(unit(2));
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt').mockRejectedValueOnce(new AuthApiError(code, status));
  await openActivity();
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByRole('heading', { name: heading })).toBeTruthy();
  expect(stored()).toBeNull();
  fireEvent.click(screen.getByRole('button', { name: 'Reload the unit' }));
  expect(await screen.findByRole('button', { name: 'Submit answer' })).toBeTruthy();
  expect(load).toHaveBeenCalledTimes(2);
  expect(submit).toHaveBeenCalledTimes(1);
  for (const radio of screen.getAllByRole('radio')) expect((radio as HTMLInputElement).checked).toBe(false);

  submit.mockImplementation(async (_a, request) => ack(request));
  fireEvent.click(screen.getByRole('radio', { name: '私は学生です。' }));
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByRole('heading', { name: 'Correct' })).toBeTruthy();
  expect(submit.mock.calls[1][1].attemptId).not.toBe(submit.mock.calls[0][1].attemptId);
  expect(submit.mock.calls[1][1].baseVersion).toBe(2);
});

test.each([
  [401, 'UNAUTHORIZED', 'Sign in to practise'],
  [403, 'PROFILE_INCOMPLETE', 'Your learning profile is needed'],
])('POST %i %s shows its own state and keeps the pending attempt for a retry after sign-in', async (status, code, heading) => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit());
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt').mockRejectedValueOnce(new AuthApiError(code, status));
  await openActivity();
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByRole('heading', { name: heading })).toBeTruthy();
  expect(submit).toHaveBeenCalledTimes(1);
  expect(stored()).toContain(submit.mock.calls[0][1].attemptId);
  expect(document.body.textContent).not.toMatch(/Correct answer|Use は|saved by the server/);
});

test('Japanese inside English unit copy and credits is marked lang="ja"', async () => {
  const mixed = unit();
  mixed.titleEn = 'Self-introduction 自己紹介';
  mixed.objectiveEn = 'Say です politely.';
  mixed.activity.prompt = 'Which sentence uses 学生?';
  mixed.activity.attribution = [{ componentKey: 'prompt', text: 'JaLish 編集部' }];
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(mixed);
  render(<SelfIntroductionPractice />);
  await screen.findByRole('button', { name: 'Start practice' });
  const marked = () => [...document.querySelectorAll('[lang="ja"]')].map(node => node.textContent);
  expect(marked()).toEqual(expect.arrayContaining(['自己紹介', 'です']));
  fireEvent.click(screen.getByRole('button', { name: 'Start practice' }));
  await screen.findByRole('button', { name: 'Submit answer' });
  expect(marked()).toEqual(expect.arrayContaining(['自己紹介', '学生', '編集部']));
});

test('a Japanese prompt keeps lang="ja" while saving, unconfirmed and in review', async () => {
  const mixed = unit();
  mixed.activity.prompt = 'Which sentence uses 学生?';
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(mixed);
  let resolve!: (value: LearningAttemptResult) => void;
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt')
    .mockRejectedValueOnce(new TypeError('Failed to fetch'))
    .mockImplementationOnce(() => new Promise(done => { resolve = done; }));
  await openActivity();
  const promptMarked = () => [...document.querySelectorAll('.learn-prompt [lang="ja"]')].map(node => node.textContent);
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByRole('heading', { name: 'Not confirmed yet' })).toBeTruthy();
  expect(promptMarked()).toEqual(['学生']);
  fireEvent.click(screen.getByRole('button', { name: 'Retry to check' }));
  expect(await screen.findByRole('heading', { name: 'Saving your answer' })).toBeTruthy();
  expect(promptMarked()).toEqual(['学生']);
  resolve(ack(submit.mock.calls[1][1]));
  fireEvent.click(await screen.findByRole('button', { name: 'Review this question' }));
  expect(await screen.findByRole('heading', { name: 'Review' })).toBeTruthy();
  expect(promptMarked()).toEqual(['学生']);
});

test('POST 403 PROFILE_INCOMPLETE marks 日本語 in the alert as Japanese', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit());
  vi.spyOn(learningUnitApi, 'submitAttempt').mockRejectedValueOnce(new AuthApiError('PROFILE_INCOMPLETE', 403));
  await openActivity();
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  const alert = await screen.findByRole('alert');
  expect([...alert.querySelectorAll('[lang="ja"]')].map(node => node.textContent)).toEqual(['日本語']);
});

test('offline before submit keeps the choice and sends nothing', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit());
  const submit = vi.spyOn(learningUnitApi, 'submitAttempt');
  await openActivity();
  const online = vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(false);
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByText(/You are offline\. Your choice is kept/)).toBeTruthy();
  expect((screen.getByRole('radio', { name: '私は先生です。' }) as HTMLInputElement).checked).toBe(true);
  expect(submit).not.toHaveBeenCalled();
  expect(stored()).toBeNull();
  online.mockRestore();
});

test('discarding an unconfirmed attempt clears the retry record and reloads', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit());
  vi.spyOn(learningUnitApi, 'submitAttempt').mockRejectedValue(new TypeError('Failed to fetch'));
  await openActivity();
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  expect(await screen.findByRole('heading', { name: 'Not confirmed yet' })).toBeTruthy();
  expect(stored()).not.toBeNull();
  fireEvent.click(screen.getByRole('button', { name: 'Discard this attempt' }));
  expect(await screen.findByRole('button', { name: 'Start practice' })).toBeTruthy();
  expect(stored()).toBeNull();
});

test('the retry record never contains tokens or email', async () => {
  vi.spyOn(learningUnitApi, 'selfIntroduction').mockResolvedValue(unit());
  vi.spyOn(learningUnitApi, 'submitAttempt').mockRejectedValue(new TypeError('Failed to fetch'));
  await openActivity();
  fireEvent.click(screen.getByRole('button', { name: 'Submit answer' }));
  await screen.findByRole('heading', { name: 'Not confirmed yet' });
  const everything = JSON.stringify({ ...sessionStorage }) + JSON.stringify({ ...localStorage });
  expect(everything).not.toContain(profile.email);
  expect(everything).not.toMatch(/token|bearer/i);
});
