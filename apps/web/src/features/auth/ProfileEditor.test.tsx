import { afterEach, expect, test, vi } from 'vitest';
import { useState } from 'react';
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { authApi, AuthApiError } from './api';
import { ProfileEditor } from './ProfileEditor';
import type { Profile } from './types';

const profile: Profile = {
  id: '00000000-0000-4000-8000-000000000001', email: 'learner@example.invalid',
  knownLanguage: null, targetLanguage: null, englishLevel: null, japaneseLevel: null,
  timezone: null, dailyGoalMinutes: null, version: 0,
};

afterEach(() => { cleanup(); vi.restoreAllMocks(); });

test('new profile sends independent nullable levels and confirms only after server ACK', async () => {
  let confirm!: (value: Profile) => void;
  const update = vi.spyOn(authApi, 'updateMe').mockImplementation(() => new Promise(resolve => { confirm = resolve; }));
  const changed = vi.fn();
  render(<ProfileEditor profile={profile} onProfileChange={changed} />);
  expect(screen.getByRole('radio', { name: /Japanese through English/i })).toHaveProperty('checked', true);
  expect(screen.getAllByRole('option', { name: 'Not sure yet' })).toHaveLength(2);
  fireEvent.change(screen.getByRole('textbox', { name: /Timezone/i }), { target: { value: 'Asia/Ho_Chi_Minh' } });
  fireEvent.click(screen.getByRole('button', { name: 'Save profile' }));
  await waitFor(() => expect(update).toHaveBeenCalledWith({
    knownLanguage: 'en', targetLanguage: 'ja', englishLevel: null, japaneseLevel: null,
    timezone: 'Asia/Ho_Chi_Minh', dailyGoalMinutes: 15, version: 0,
  }));
  expect(screen.queryByText('Profile saved by the server.')).toBeNull();
  expect(screen.getByRole('textbox', { name: /Timezone/i }).closest('.workspace-profile-fields')).toHaveProperty('disabled', true);
  confirm({ ...profile, knownLanguage: 'en', targetLanguage: 'ja', timezone: 'Asia/Ho_Chi_Minh', dailyGoalMinutes: 15, version: 1 });
  expect(await screen.findByText('Profile saved by the server.')).toBeTruthy();
  expect(changed).toHaveBeenCalledWith(expect.objectContaining({ version: 1 }));
});

test('stale version blocks another save until explicit reload', async () => {
  const update = vi.spyOn(authApi, 'updateMe').mockRejectedValueOnce(new AuthApiError('STALE_PROFILE', 409))
    .mockResolvedValueOnce({ ...profile, version: 3, knownLanguage: 'ja', targetLanguage: 'en', timezone: 'UTC', dailyGoalMinutes: 20 });
  const reload = vi.spyOn(authApi, 'me').mockResolvedValue({ ...profile, version: 2, knownLanguage: 'ja', targetLanguage: 'en', timezone: 'UTC', dailyGoalMinutes: 20 });
  function Harness() {
    const [current, setCurrent] = useState(profile);
    return <ProfileEditor profile={current} onProfileChange={setCurrent} />;
  }
  render(<Harness />);
  fireEvent.click(screen.getByRole('radio', { name: /English through Japanese/i }));
  fireEvent.click(screen.getByRole('button', { name: 'Save profile' }));
  expect(await screen.findByRole('alert')).toHaveProperty('textContent', expect.stringContaining('Reload the latest version'));
  expect(screen.getByRole('button', { name: 'Save profile' })).toHaveProperty('disabled', true);
  expect(screen.getByRole('radio', { name: /English through Japanese/i })).toHaveProperty('checked', true);
  fireEvent.click(screen.getByRole('button', { name: 'Reload profile' }));
  await waitFor(() => expect(reload).toHaveBeenCalledTimes(1));
  await waitFor(() => expect(screen.getByRole('button', { name: 'Save profile' })).toHaveProperty('disabled', false));
  fireEvent.click(screen.getByRole('button', { name: 'Save profile' }));
  await waitFor(() => expect(update.mock.calls[1][0].version).toBe(2));
});

test('uncertain save does not claim success and requires reload', async () => {
  const update = vi.spyOn(authApi, 'updateMe').mockRejectedValue(new Error('offline'));
  const reload = vi.spyOn(authApi, 'me').mockRejectedValue(new Error('offline'));
  render(<ProfileEditor profile={profile} onProfileChange={vi.fn()} />);
  fireEvent.click(screen.getByRole('button', { name: 'Save profile' }));
  expect(await screen.findByRole('alert')).toHaveProperty('textContent', expect.stringContaining('not confirmed'));
  expect(screen.queryByText('Profile saved by the server.')).toBeNull();
  expect(screen.getByRole('button', { name: 'Save profile' })).toHaveProperty('disabled', true);
  fireEvent.click(screen.getByRole('button', { name: 'Reload profile' }));
  await waitFor(() => expect(reload).toHaveBeenCalledTimes(1));
  expect(screen.getByRole('button', { name: 'Save profile' })).toHaveProperty('disabled', true);
  expect(update).toHaveBeenCalledTimes(1);
});
