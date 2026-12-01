import { afterEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { App } from './App';
import { api, ApiProblem } from './features/lesson/api';
import { previewAttempt, previewCards, previewUnit } from './features/lesson/demo';

afterEach(() => { cleanup(); vi.unstubAllGlobals(); vi.restoreAllMocks(); });

async function enterConnectedPractice() {
  vi.spyOn(api, 'start').mockResolvedValue({ mode: 'connected' });
  vi.spyOn(api, 'profile').mockResolvedValue({});
  vi.spyOn(api, 'unit').mockResolvedValue({ unit: previewUnit, progress: { attempted: false } });
  render(<App />);
  fireEvent.click(screen.getByRole('radio', { name: /Connected demo/i }));
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Explore this unit/i }));
  fireEvent.click(screen.getByRole('button', { name: /Begin lesson/i }));
  fireEvent.click(screen.getByRole('button', { name: /Try the question/i }));
  fireEvent.click(screen.getByRole('radio', { name: /私は学生です/i }));
}

test('preview review answer is absent from the DOM until reveal', async () => {
  render(<App />);
  expect(screen.getByText('Preview · not saved')).toBeTruthy();
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Explore this unit/i }));
  fireEvent.click(screen.getByRole('button', { name: /Begin lesson/i }));
  fireEvent.click(screen.getByRole('button', { name: /Try the question/i }));
  fireEvent.click(screen.getByRole('radio', { name: /私は学生です/i }));
  fireEvent.click(screen.getByRole('button', { name: /Submit answer/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Review both directions/i }));
  await screen.findByRole('button', { name: /Reveal answer/i });
  expect(screen.queryByText('学生')).toBeNull();
  expect(screen.queryByRole('button', { name: /Again/i })).toBeNull();
  fireEvent.click(screen.getByRole('button', { name: /Reveal answer/i }));
  expect(screen.getByText('学生')).toBeTruthy();
  expect(screen.getByRole('button', { name: /Again/i })).toBeTruthy();
  expect(document.activeElement).toBe(screen.getByText('学生'));
});

test('starting connected demo clears preview choices and direction', async () => {
  vi.spyOn(api, 'start').mockResolvedValue({ mode: 'connected' });
  vi.spyOn(api, 'profile').mockResolvedValue({});
  vi.spyOn(api, 'unit').mockResolvedValue({ unit: previewUnit, progress: { attempted: false } });
  render(<App />);
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Explore this unit/i }));
  fireEvent.click(screen.getByRole('button', { name: /Begin lesson/i }));
  fireEvent.click(screen.getByRole('button', { name: /Try the question/i }));
  fireEvent.click(screen.getByRole('radio', { name: /私は先生です/i }));
  fireEvent.click(screen.getByRole('button', { name: /JaLish start/i }));
  fireEvent.click(screen.getByRole('radio', { name: /Connected demo/i }));
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Explore this unit/i }));
  fireEvent.click(screen.getByRole('button', { name: /Begin lesson/i }));
  fireEvent.click(screen.getByRole('button', { name: /Try the question/i }));
  expect(screen.getByRole('radio', { name: /私は先生です/i })).toHaveProperty('checked', false);
  expect(screen.getByRole('button', { name: /Submit answer/i })).toHaveProperty('disabled', true);
});

test('preview states distinguish empty and stale without implying a saved answer', async () => {
  render(<App />);
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  await screen.findByRole('heading', { name: /Your path starts/i });
  expect(document.activeElement).toBe(screen.getByRole('main'));
  fireEvent.click(screen.getByText('Preview other interface states'));
  fireEvent.click(screen.getByRole('button', { name: 'empty' }));
  expect(screen.getByRole('heading', { name: 'Nothing due right now' })).toBeTruthy();
  fireEvent.click(screen.getByRole('button', { name: 'Back to unit' }));
  expect(screen.getByRole('heading', { name: /Self-introduction/i })).toBeTruthy();
  fireEvent.click(screen.getByRole('button', { name: 'stale' }));
  expect(screen.getByText(/earlier rating was not applied/i)).toBeTruthy();
  expect(screen.queryByText('Review saved by the server.')).toBeNull();
});

test('connected mode keeps onboarding visible when the server cannot confirm a session', async () => {
  vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('offline')));
  render(<App />);
  fireEvent.click(screen.getByRole('radio', { name: /Connected demo/i }));
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  expect(await screen.findByRole('alert')).toHaveProperty('textContent', 'We could not confirm the save. Check your connection and retry.');
  expect(screen.getByRole('heading', { name: 'How would you like to learn?' })).toBeTruthy();
  expect(screen.queryByRole('heading', { name: /Your path starts/i })).toBeNull();
});

test('connected mode explains an unavailable local API', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('<html>Bad gateway</html>', { status: 502 })));
  render(<App />);
  fireEvent.click(screen.getByRole('radio', { name: /Connected demo/i }));
  fireEvent.click(screen.getByRole('button', { name: /Start learning/i }));
  expect(await screen.findByRole('alert')).toHaveProperty('textContent', 'The connected demo is unavailable. Check the local API and retry.');
  expect(screen.getByRole('heading', { name: 'How would you like to learn?' })).toBeTruthy();
});

test('unconfirmed answer retains its ID and choice until retry is confirmed', async () => {
  const attempt = vi.spyOn(api, 'attempt')
    .mockRejectedValueOnce(new ApiProblem('NETWORK', 'We could not confirm the save.', 0))
    .mockResolvedValueOnce(previewAttempt(previewUnit.question.options[0].id));
  await enterConnectedPractice();
  fireEvent.click(screen.getByRole('button', { name: /Submit answer/i }));
  await screen.findByText(/It may already have reached the server/i);
  expect(screen.getByRole('button', { name: /Back to lesson/i })).toHaveProperty('disabled', true);
  expect(screen.getByRole('radio', { name: /私は学生です/i })).toHaveProperty('checked', true);
  fireEvent.click(screen.getByRole('button', { name: /Retry submission/i }));
  await screen.findByRole('heading', { name: /That is right/i });
  expect(attempt).toHaveBeenCalledTimes(2);
  expect(attempt.mock.calls[1][0]).toBe(attempt.mock.calls[0][0]);
});

test('unconfirmed review locks direction and retries the same event and rating', async () => {
  vi.spyOn(api, 'attempt').mockResolvedValue(previewAttempt(previewUnit.question.options[0].id));
  vi.spyOn(api, 'cards').mockImplementation(async direction => ({ cards: previewCards(direction) }));
  const review = vi.spyOn(api, 'review')
    .mockRejectedValueOnce(new ApiProblem('NETWORK', 'We could not confirm the save.', 0))
    .mockResolvedValueOnce({ accepted: true, scheduleVersion: 1, dueAt: '2026-11-19T00:00:00Z' });
  await enterConnectedPractice();
  fireEvent.click(screen.getByRole('button', { name: /Submit answer/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Review both directions/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Reveal answer/i }));
  fireEvent.click(screen.getByRole('button', { name: /Good/i }));
  await screen.findByText(/It may already have reached the server/i);
  expect(screen.getByRole('button', { name: /日本語 → English/i })).toHaveProperty('disabled', true);
  expect(screen.getByRole('button', { name: /Overview/i })).toHaveProperty('disabled', true);
  fireEvent.click(screen.getByRole('button', { name: /Retry the same review/i }));
  await waitFor(() => expect(review).toHaveBeenCalledTimes(2));
  expect(review.mock.calls[1][0]).toBe(review.mock.calls[0][0]);
  expect(review.mock.calls[1][3]).toBe(review.mock.calls[0][3]);
  expect(await screen.findByText('Review saved by the server.')).toBeTruthy();
});

test('stale review reloads the card and requires another reveal before rating', async () => {
  vi.spyOn(api, 'attempt').mockResolvedValue(previewAttempt(previewUnit.question.options[0].id));
  const originalCards = previewCards('en_to_ja');
  const cards = vi.spyOn(api, 'cards')
    .mockResolvedValueOnce({ cards: originalCards })
    .mockResolvedValueOnce({ cards: originalCards.map(card => ({ ...card, version: 1 })) });
  vi.spyOn(api, 'review').mockRejectedValue(new ApiProblem('STALE_REVIEW', 'stale', 409));
  await enterConnectedPractice();
  fireEvent.click(screen.getByRole('button', { name: /Submit answer/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Review both directions/i }));
  fireEvent.click(await screen.findByRole('button', { name: /Reveal answer/i }));
  fireEvent.click(screen.getByRole('button', { name: /Good/i }));
  await screen.findByText(/This card changed on another device/i);
  expect(cards).toHaveBeenCalledTimes(2);
  expect(screen.getByRole('button', { name: /Reveal answer/i })).toBeTruthy();
  expect(screen.queryByRole('button', { name: /Good/i })).toBeNull();
  expect(screen.queryByText('Review saved by the server.')).toBeNull();
});
