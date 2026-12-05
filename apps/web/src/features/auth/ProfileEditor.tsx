import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { authApi, AuthApiError } from './api';
import type { Profile, ProfileUpdate } from './types';

type Draft = Omit<ProfileUpdate, 'version' | 'targetLanguage' | 'dailyGoalMinutes'> & { dailyGoalMinutes: string };

function fromProfile(profile: Profile): Draft {
  return {
    knownLanguage: profile.knownLanguage === 'ja' ? 'ja' : 'en',
    englishLevel: profile.englishLevel,
    japaneseLevel: profile.japaneseLevel,
    timezone: profile.timezone ?? Intl.DateTimeFormat().resolvedOptions().timeZone ?? 'UTC',
    dailyGoalMinutes: String(profile.dailyGoalMinutes ?? 15),
  };
}

export function ProfileEditor({ profile, onProfileChange }: { profile: Profile; onProfileChange: (next: Profile) => void }) {
  const [draft, setDraft] = useState<Draft>(() => fromProfile(profile));
  const [busy, setBusy] = useState(false);
  const [needsReload, setNeedsReload] = useState(false);
  const [feedback, setFeedback] = useState<{ text: string; error: boolean } | null>(null);
  useEffect(() => { setDraft(fromProfile(profile)); }, [profile]);

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (busy || needsReload) return;
    const minutes = Number(draft.dailyGoalMinutes);
    if (!Number.isInteger(minutes) || minutes < 5 || minutes > 120) {
      setFeedback({ text: 'Choose a whole-number daily goal between 5 and 120 minutes.', error: true });
      return;
    }
    setBusy(true); setFeedback(null);
    try {
      const next = await authApi.updateMe({
        ...draft,
        targetLanguage: draft.knownLanguage === 'en' ? 'ja' : 'en',
        dailyGoalMinutes: minutes,
        timezone: draft.timezone.trim(),
        version: profile.version,
      });
      onProfileChange(next);
      setFeedback({ text: 'Profile saved by the server.', error: false });
    } catch (error) {
      if (error instanceof AuthApiError && error.status === 400) {
        setFeedback({ text: 'Check the language levels, IANA timezone and daily goal, then try again.', error: true });
      } else if (error instanceof AuthApiError && error.status === 401) {
        setNeedsReload(true);
        setFeedback({ text: 'Your session ended. Sign in again before saving this profile.', error: true });
      } else {
        setNeedsReload(true);
        setFeedback({ text: error instanceof AuthApiError && error.status === 409
          ? 'This profile changed elsewhere. Reload the latest version before saving again.'
          : 'The save was not confirmed. Reload the profile before trying again.', error: true });
      }
    } finally { setBusy(false); }
  }

  async function reload() {
    if (busy) return;
    setBusy(true); setFeedback(null);
    try {
      const latest = await authApi.me();
      setDraft(fromProfile(latest));
      onProfileChange(latest);
      setNeedsReload(false);
      setFeedback({ text: 'Latest profile loaded. Review it before saving.', error: false });
    } catch {
      setFeedback({ text: 'Could not reload the profile. Check your connection or sign in again.', error: true });
    } finally { setBusy(false); }
  }

  return <section className="workspace-card workspace-profile" aria-labelledby="profile-title">
    <div className="workspace-profile-heading"><div><h2 id="profile-title">Learning profile</h2>
      <p>Choose your starting point. Levels are self-reported, not a certificate.</p></div>
      <span>Version {profile.version}</span></div>
    <form className="workspace-form" onSubmit={event => void save(event)}>
      <fieldset className="workspace-profile-fields" disabled={busy}>
      <fieldset className="workspace-direction"><legend>Learning direction</legend>
        <label><input type="radio" name="known-language" checked={draft.knownLanguage === 'en'}
          onChange={() => setDraft({ ...draft, knownLanguage: 'en' })} /> Japanese through English <small>English → 日本語 · sample available</small></label>
        <label><input type="radio" name="known-language" checked={draft.knownLanguage === 'ja'}
          onChange={() => setDraft({ ...draft, knownLanguage: 'ja' })} /> English through Japanese <small>日本語 → English · full course not yet available</small></label>
      </fieldset>
      <div className="workspace-profile-grid">
        <label>English level
          <select value={draft.englishLevel ?? ''} onChange={event => setDraft({ ...draft, englishLevel: event.target.value as Draft['englishLevel'] || null })}>
            <option value="">Not sure yet</option><option value="A2">A2</option><option value="B1">B1</option><option value="B2">B2</option><option value="C1">C1</option>
          </select></label>
        <label>Japanese level
          <select value={draft.japaneseLevel ?? ''} onChange={event => setDraft({ ...draft, japaneseLevel: event.target.value as Draft['japaneseLevel'] || null })}>
            <option value="">Not sure yet</option><option value="N5">N5</option><option value="N4">N4</option><option value="N3">N3</option><option value="N2">N2</option><option value="N1">N1</option>
          </select></label>
        <label>Timezone (IANA name)
          <input required value={draft.timezone} onChange={event => setDraft({ ...draft, timezone: event.target.value })} placeholder="Asia/Ho_Chi_Minh" autoComplete="off" />
        </label>
        <label>Daily goal (minutes)
          <input required type="number" min="5" max="120" step="1" value={draft.dailyGoalMinutes}
            onChange={event => setDraft({ ...draft, dailyGoalMinutes: event.target.value })} />
        </label>
      </div>
      </fieldset>
      <div className="workspace-actions"><button type="submit" disabled={busy || needsReload}>{busy ? 'Working…' : 'Save profile'}</button>
        <button type="button" className="workspace-secondary" disabled={busy} onClick={() => void reload()}>Reload profile</button></div>
      {feedback && <p role={feedback.error ? 'alert' : 'status'}>{feedback.text}</p>}
    </form>
  </section>;
}
