import type { Access, ApiError, Profile, ProfileUpdate } from './types';

let accessToken: string | null = null;
let refreshPending: Promise<Access> | null = null;
function csrfCookie(): string {
  const raw = document.cookie.split('; ').find(part => part.startsWith('XSRF-TOKEN='));
  return raw ? decodeURIComponent(raw.slice('XSRF-TOKEN='.length)) : '';
}
export class AuthApiError extends Error {
  constructor(public code: string, public status: number) { super(code); }
}
async function send<T>(path: string, method: string, body?: object, bearer = false): Promise<T> {
  const headers: Record<string, string> = {};
  if (method !== 'GET') {
    if (!csrfCookie()) await fetch('/api/v1/auth/csrf', { credentials: 'same-origin', cache: 'no-store' });
    headers['X-XSRF-TOKEN'] = csrfCookie();
    if (body !== undefined) headers['Content-Type'] = 'application/json';
  }
  if (bearer && accessToken) headers.Authorization = `Bearer ${accessToken}`;
  const response = await fetch(`/api/v1${path}`, {
    method, headers, credentials: 'same-origin', cache: 'no-store',
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => null) as ApiError | null;
    throw new AuthApiError(problem?.code ?? 'REQUEST_FAILED', response.status);
  }
  return response.status === 204 ? undefined as T : response.json() as Promise<T>;
}
function keep(access: Access): Access { accessToken = access.accessToken; return access; }
export const authApi = {
  csrf: () => send<{ token: string }>('/auth/csrf', 'GET'),
  register: (email: string, password: string) => send<{ status: string }>('/auth/register', 'POST', { email, password }),
  resend: (email: string) => send<{ status: string }>('/auth/resend-verification', 'POST', { email }),
  verify: (token: string) => send<{ status: string }>('/auth/verify', 'POST', { token }),
  login: async (email: string, password: string) => keep(await send<Access>('/auth/login', 'POST', { email, password })),
  refresh: () => {
    if (!refreshPending) refreshPending = send<Access>('/auth/refresh', 'POST')
      .then(keep).finally(() => { refreshPending = null; });
    return refreshPending;
  },
  logout: async () => { try { await send<void>('/auth/logout', 'POST'); } finally { accessToken = null; } },
  me: async () => { if (!accessToken) await authApi.refresh(); return send<Profile>('/users/me', 'GET', undefined, true); },
  updateMe: async (profile: ProfileUpdate) => { if (!accessToken) await authApi.refresh(); return send<Profile>('/users/me', 'PUT', profile, true); },
  authenticated: async <T>(path: string, method = 'GET', body?: object): Promise<T> => {
    if (!accessToken) await authApi.refresh();
    try { return await send<T>(path, method, body, true); }
    catch (error) {
      if (error instanceof AuthApiError && error.status === 401) {
        await authApi.refresh(); return send<T>(path, method, body, true);
      }
      throw error;
    }
  },
};
