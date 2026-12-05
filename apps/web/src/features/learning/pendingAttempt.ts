import type { LearningAttemptRequest } from './api';

/**
 * An attempt whose outcome is not yet known to the client. It is kept in sessionStorage so a reload can
 * retry the SAME attemptId and payload. It holds the signed-in user's ID only to avoid replaying it for
 * another account; it never holds tokens or email. Cleared on ACK, sign-out, conflict or explicit discard.
 */
export type PendingAttempt = {
  schema: 1;
  userId: string;
  activityId: string;
  prompt: string;
  options: { id: string; text: string }[];
  request: LearningAttemptRequest;
};

const KEY = 'jalish.learning.pendingAttempt';

function storage(): Storage | null {
  try { return window.sessionStorage; } catch { return null; }
}

function isPending(value: unknown): value is PendingAttempt {
  const pending = value as PendingAttempt | null;
  return !!pending && pending.schema === 1 && typeof pending.userId === 'string'
    && typeof pending.activityId === 'string' && typeof pending.prompt === 'string'
    && Array.isArray(pending.options) && !!pending.request
    && typeof pending.request.attemptId === 'string' && typeof pending.request.selectedOptionId === 'string'
    && typeof pending.request.baseVersion === 'number';
}

export function savePendingAttempt(pending: PendingAttempt): void {
  storage()?.setItem(KEY, JSON.stringify(pending));
}

/** Returns the pending attempt of this user, discarding anything malformed or left by another account. */
export function loadPendingAttempt(userId: string): PendingAttempt | null {
  const store = storage();
  const raw = store?.getItem(KEY);
  if (!raw) return null;
  try {
    const parsed: unknown = JSON.parse(raw);
    if (isPending(parsed) && parsed.userId === userId) return parsed;
  } catch { /* malformed: discard below */ }
  store?.removeItem(KEY);
  return null;
}

export function clearPendingAttempt(): void {
  storage()?.removeItem(KEY);
}
