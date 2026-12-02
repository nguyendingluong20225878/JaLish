import { authApi } from '../auth/api';
import type { CreatePair, Draft, Pair, RevisionReview } from './types';

export const contentApi = {
  search: async (query: string, cursor?: string, limit = 20): Promise<Pair[]> => {
    const params = new URLSearchParams({ query, limit: String(limit) });
    if (cursor) params.set('cursor', cursor);
    const response = await fetch(`/api/v1/vocabulary?${params}`, { cache: 'no-store' });
    if (!response.ok) throw new Error(`SEARCH_${response.status}`);
    return response.json() as Promise<Pair[]>;
  },
  detail: async (id: string): Promise<Pair> => {
    const response = await fetch(`/api/v1/pairs/${encodeURIComponent(id)}`, { cache: 'no-store' });
    if (!response.ok) throw new Error(`PAIR_${response.status}`);
    return response.json() as Promise<Pair>;
  },
  create: (input: CreatePair) => authApi.authenticated<Draft>('/cms/pairs', 'POST', input),
  review: (id: string) => authApi.authenticated<RevisionReview>(`/cms/revisions/${encodeURIComponent(id)}`),
  submit: (draft: Draft) => authApi.authenticated<Draft>(`/cms/revisions/${draft.revisionId}/submit`, 'POST', { version: draft.version }),
  approve: (draft: Draft, rightsConfirmed: boolean) => authApi.authenticated<Draft>(`/cms/revisions/${draft.revisionId}/approve`, 'POST', { version: draft.version, rightsConfirmed }),
  publish: (draft: Draft) => authApi.authenticated<Draft>(`/cms/revisions/${draft.revisionId}/publish`, 'POST', { version: draft.version }),
};
