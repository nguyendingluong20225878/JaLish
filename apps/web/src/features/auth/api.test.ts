import { afterEach, expect, test, vi } from 'vitest';
import { authApi } from './api';
import type { ProfileUpdate } from './types';

afterEach(() => { vi.unstubAllGlobals(); vi.restoreAllMocks(); });

test('profile save refreshes an expired access token and preserves the version', async () => {
  document.cookie = 'XSRF-TOKEN=fixture-csrf';
  const update: ProfileUpdate = {
    knownLanguage: 'en', targetLanguage: 'ja', englishLevel: null, japaneseLevel: null,
    timezone: 'UTC', dailyGoalMinutes: 15, version: 4,
  };
  const calls: { path: string; method: string; authorization: string | null; body: string | undefined }[] = [];
  const fetchMock = vi.fn(async (input: RequestInfo | URL, init?: RequestInit) => {
    const path = String(input);
    calls.push({ path, method: init?.method ?? 'GET', authorization: new Headers(init?.headers).get('Authorization'), body: init?.body as string | undefined });
    if (path.endsWith('/auth/login')) return new Response(JSON.stringify({ accessToken: 'old-fixture', expiresIn: 900 }), { status: 200 });
    if (path.endsWith('/auth/refresh')) return new Response(JSON.stringify({ accessToken: 'new-fixture', expiresIn: 900 }), { status: 200 });
    if (path.endsWith('/users/me') && calls.filter(call => call.path.endsWith('/users/me')).length === 1)
      return new Response(JSON.stringify({ code: 'UNAUTHORIZED' }), { status: 401 });
    return new Response(JSON.stringify({ id: 'fixture-id', email: 'learner@example.invalid', ...update, version: 5 }), { status: 200 });
  });
  vi.stubGlobal('fetch', fetchMock);
  await authApi.login('learner@example.invalid', 'fixture-password');
  const saved = await authApi.updateMe(update);
  expect(saved.version).toBe(5);
  const writes = calls.filter(call => call.path.endsWith('/users/me'));
  expect(writes).toHaveLength(2);
  expect(writes.map(call => call.authorization)).toEqual(['Bearer old-fixture', 'Bearer new-fixture']);
  expect(writes[1].body).toBe(writes[0].body);
  expect(JSON.parse(writes[1].body ?? '{}').version).toBe(4);
});
