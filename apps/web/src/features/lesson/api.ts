import type { ApiErrorBody, AttemptResult, Card, Direction, Unit } from './types';

export class ApiProblem extends Error {
  constructor(public code: string, message: string, public status: number, public requestId?: string) { super(message); }
}

async function request<T>(path: string, method = 'GET', body?: object): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`/api/v1/demo${path}`, {
      method, credentials: 'same-origin', cache: 'no-store',
      headers: method === 'GET' ? {} : { 'Content-Type': 'application/json', 'X-JaLish-Demo': '1' },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiProblem('NETWORK', method === 'GET'
      ? 'We could not load this content. Check your connection and retry.'
      : 'We could not confirm the save. Check your connection and retry.', 0);
  }
  if (!response.ok) {
    const data = await response.json().catch(() => ({})) as Partial<ApiErrorBody>;
    const fallback = response.status >= 500
      ? 'The connected demo is unavailable. Check the local API and retry.'
      : 'Something went wrong. Retry.';
    throw new ApiProblem(data.code ?? 'API_ERROR', data.message ?? fallback, response.status, data.requestId);
  }
  return response.json() as Promise<T>;
}

export const api = {
  start: () => request<{ mode: string }>('/sessions', 'POST', {}),
  profile: (knownLevel: string) => request('/profile', 'PUT', { knownLanguage: 'en', targetLanguage: 'ja', knownLevel, targetLevel: 'N5' }),
  unit: () => request<{ unit: Unit; progress: { attempted: boolean } }>('/unit'),
  attempt: (attemptId: string, unit: Unit, optionId: string) => request<AttemptResult>('/attempts', 'POST', {
    attemptId, unitRevisionId: unit.revisionId, questionId: unit.question.id, optionId,
  }),
  cards: (direction: Direction) => request<{ cards: Card[] }>(`/reviews?direction=${direction}`),
  review: (eventId: string, card: Card, direction: Direction, rating: number) => request<{ accepted: boolean; scheduleVersion: number; dueAt: string }>('/reviews', 'POST', {
    eventId, pairId: card.pairId, pairRevisionId: card.pairRevisionId, direction, baseVersion: card.version, rating,
  }),
};
