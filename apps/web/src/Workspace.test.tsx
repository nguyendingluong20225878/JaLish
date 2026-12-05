import { afterEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { Workspace } from './Workspace';
import { authApi } from './features/auth/api';
import type { Profile } from './features/auth/types';
import { savePendingAttempt } from './features/learning/pendingAttempt';

afterEach(() => { cleanup(); vi.restoreAllMocks(); });

test('sign-out hides profile, clears password and learning retry data even when server confirmation fails', async () => {
  history.replaceState(null, '', '/account');
  const profile: Profile = {
    id: '00000000-0000-4000-8000-000000000001', email: 'learner@example.invalid',
    knownLanguage: 'en', targetLanguage: 'ja', englishLevel: null, japaneseLevel: null,
    timezone: 'UTC', dailyGoalMinutes: 15, version: 1,
  };
  vi.spyOn(authApi, 'login').mockResolvedValue({ accessToken: 'fixture', expiresIn: 900 });
  vi.spyOn(authApi, 'me').mockResolvedValue(profile);
  vi.spyOn(authApi, 'logout').mockRejectedValue(new Error('offline'));
  render(<Workspace />);
  fireEvent.change(screen.getByRole('textbox', { name: 'Email' }), { target: { value: 'learner@example.invalid' } });
  fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'fixture-password' } });
  fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));
  expect(await screen.findByRole('heading', { name: 'Learning profile' })).toBeTruthy();
  expect(screen.queryByLabelText('Password')).toBeNull();
  expect(screen.queryByRole('button', { name: 'Register' })).toBeNull();
  expect(screen.getByRole('link', { name: 'Start the Self-introduction practice' })).toBeTruthy();
  savePendingAttempt({ schema: 1, userId: profile.id, activityId: 'a-1', prompt: 'p', options: [],
    request: { attemptId: '11111111-1111-4111-8111-111111111111', unitRevisionId: 'u', activityRevisionId: 'a',
      pairRevisionId: 'p', selectedOptionId: 'o', baseVersion: 0 } });
  fireEvent.click(screen.getByRole('button', { name: 'Sign out' }));
  expect(await screen.findByRole('status')).toHaveProperty('textContent', expect.stringContaining('not confirm'));
  expect(screen.queryByRole('heading', { name: 'Learning profile' })).toBeNull();
  expect(screen.getByLabelText('Password')).toHaveProperty('value', '');
  expect(sessionStorage.getItem('jalish.learning.pendingAttempt')).toBeNull();
});
