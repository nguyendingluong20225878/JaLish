import { useEffect, useState } from 'react';
import { authApi, AuthApiError } from './features/auth/api';
import { contentApi } from './features/content/api';
import { UnitRevisionReview } from './features/content/UnitRevisionReview';
import type { Profile } from './features/auth/types';
import { ProfileEditor } from './features/auth/ProfileEditor';
import { SelfIntroductionPractice } from './features/learning/SelfIntroductionPractice';
import { clearPendingAttempt } from './features/learning/pendingAttempt';
import type { CreatePair, Pair, RevisionReview } from './features/content/types';
import './workspace.css';

type Screen = 'account' | 'verify' | 'learn' | 'vocabulary' | 'cms';
const fields: { key: keyof CreatePair; label: string; long?: boolean }[] = [
  { key: 'englishLemma', label: 'English lemma' }, { key: 'japaneseLemma', label: 'Japanese lemma' },
  { key: 'partOfSpeech', label: 'Part of speech' }, { key: 'englishDefinition', label: 'English sense definition', long: true },
  { key: 'japaneseSenseDefinition', label: 'Japanese sense definition in English', long: true },
  { key: 'displayEnglish', label: 'English display' }, { key: 'displayJapanese', label: 'Japanese display' },
  { key: 'japaneseReading', label: 'Japanese reading' }, { key: 'usageNoteEnglish', label: 'Usage note in English', long: true },
  { key: 'contextEnglish', label: 'English context', long: true }, { key: 'contextJapanese', label: 'Japanese context', long: true },
  { key: 'exampleEnglish', label: 'English example', long: true }, { key: 'exampleJapanese', label: 'Japanese example', long: true },
  { key: 'sourceAuthor', label: 'Source author' }, { key: 'licenseCode', label: 'License or rights code' },
];
const emptyDraft: CreatePair = {
  englishLemma: '', japaneseLemma: '', partOfSpeech: '', englishDefinition: '', japaneseSenseDefinition: '',
  displayEnglish: '', displayJapanese: '', japaneseReading: '', usageNoteEnglish: '', contextEnglish: '',
  contextJapanese: '', exampleEnglish: '', exampleJapanese: '', sourceKind: 'original', sourceUrl: null,
  sourceAuthor: '', sourceVersion: null, licenseCode: '',
};
function errorMessage(error: unknown): string {
  if (error instanceof AuthApiError) {
    if (error.code === 'RATE_LIMITED') return 'Too many requests. Wait 15 minutes and try again.';
    if (error.code === 'EMAIL_UNVERIFIED') return 'Verify your email before signing in.';
    if (error.status === 403) return 'You do not have permission for this action.';
    if (error.status === 409) return 'This version changed. Reload it before trying again.';
    return error.code.replaceAll('_', ' ').toLowerCase();
  }
  return 'The server did not confirm this action. Check your connection and retry.';
}
function PairView({ pair }: { pair: Pair }) {
  return <article className="workspace-card">
    <h3>{pair.displayEnglish} <span aria-hidden="true">↔</span> <span lang="ja">{pair.displayJapanese}</span></h3>
    <p lang="ja" className="workspace-reading">{pair.japaneseReading}</p>
    <p>{pair.definitionEnglish}</p><p>{pair.usageNoteEnglish}</p>
    <div className="workspace-pair"><p>{pair.contextEnglish}</p><p lang="ja">{pair.contextJapanese}</p></div>
    {pair.examples.map((example, index) => <div className="workspace-pair" key={index}>
      <p>{example.english}</p><p lang="ja">{example.japanese}</p>
    </div>)}
  </article>;
}
export function Workspace() {
  const screen = (location.pathname.split('/')[1] || 'account') as Screen;
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [profile, setProfile] = useState<Profile | null>(null);
  const [query, setQuery] = useState('');
  const [pairs, setPairs] = useState<Pair[] | null>(null);
  const [draftInput, setDraftInput] = useState<CreatePair>(emptyDraft);
  const [revisionId, setRevisionId] = useState('');
  const [review, setReview] = useState<RevisionReview | null>(null);
  const [rightsConfirmed, setRightsConfirmed] = useState(false);
  useEffect(() => { document.title = `${screen} · JaLish`; }, [screen]);
  useEffect(() => {
    if (screen !== 'verify') return;
    const token = new URLSearchParams(location.hash.slice(1)).get('token');
    history.replaceState(null, '', '/verify');
    if (!token) { setNotice('Verification link is missing a token.'); return; }
    setBusy(true);
    authApi.verify(token).then(() => setNotice('Email verified. You can sign in now.'))
      .catch(error => setNotice(errorMessage(error))).finally(() => setBusy(false));
  }, [screen]);
  async function run(action: () => Promise<unknown>, success: string) {
    setBusy(true); setNotice('');
    try { await action(); setNotice(success); }
    catch (error) { setNotice(errorMessage(error)); }
    finally { setBusy(false); }
  }
  async function loadReview(id = revisionId) {
    const result = await contentApi.review(id.trim());
    setReview(result); setRevisionId(id.trim()); setRightsConfirmed(false);
  }
  return <div className="workspace-shell">
    <header className="workspace-header"><a className="workspace-brand" href="/">JaLish</a>
      <nav aria-label="Workspace"><a href="/account">Account</a><a href="/learn">Learn</a><a href="/vocabulary">Vocabulary</a><a href="/cms">CMS</a><a href="/">Sample lesson</a></nav>
    </header>
    <main className="workspace-main">
      {screen === 'verify' && <section className="workspace-panel"><h1>Verify email</h1><p role="status">{busy ? 'Verifying…' : notice}</p><a href="/account">Go to sign in</a></section>}
      {screen === 'account' && <section className="workspace-panel">
        <h1>Your account</h1><p>{profile ? 'Manage your learning profile.' : 'Register, verify your email, then sign in.'}</p>
        {!profile && <div className="workspace-form"><label>Email <input type="email" autoComplete="email" value={email} onChange={event => setEmail(event.target.value)} /></label>
          <label>Password <input type="password" autoComplete="current-password" minLength={12} value={password} onChange={event => setPassword(event.target.value)} /></label>
          <div className="workspace-actions">
            <button disabled={busy} onClick={() => run(async () => { await authApi.register(email, password); setPassword(''); }, 'If the address is eligible, a verification email will arrive shortly.')}>Register</button>
            <button disabled={busy} onClick={() => run(() => authApi.resend(email), 'If verification is pending, a new email will arrive shortly.')}>Resend verification</button>
            <button disabled={busy} onClick={() => run(async () => { await authApi.login(email, password); setPassword(''); setProfile(await authApi.me()); }, 'Signed in.')}>Sign in</button>
            <button disabled={busy} onClick={() => run(async () => { setProfile(await authApi.me()); }, 'Profile loaded.')}>Load profile</button>
          </div>
        </div>}
        {profile && <div className="workspace-session"><p>Signed in as {profile.email}</p>
          <button disabled={busy} onClick={() => run(async () => { try { await authApi.logout(); } finally { clearPendingAttempt(); setProfile(null); setPassword(''); } }, 'Signed out.')}>Sign out</button></div>}
        <p role="status" aria-live="polite">{busy ? 'Sending…' : notice}</p>
        {profile && profile.knownLanguage === 'en' && profile.targetLanguage === 'ja' && <p className="workspace-next">
          <a href="/learn">Start the Self-introduction practice</a> · English → 日本語</p>}
        {profile && <ProfileEditor profile={profile} onProfileChange={setProfile} />}
      </section>}
      {screen === 'learn' && <SelfIntroductionPractice />}
      {screen === 'vocabulary' && <section className="workspace-panel">
        <h1>Published vocabulary</h1><p>Search English or Japanese senses in context.</p>
        <form onSubmit={event => { event.preventDefault(); void run(async () => { setPairs(await contentApi.search(query)); }, 'Search complete.'); }}>
          <label>Search term <input value={query} onChange={event => setQuery(event.target.value)} required /></label>
          <button disabled={busy}>Search</button>
        </form>
        <p role="status" aria-live="polite">{busy ? 'Searching…' : notice}</p>
        {pairs?.length === 0 && <p>No published pairs match this search.</p>}
        {pairs?.map(pair => <PairView key={pair.pairId} pair={pair} />)}
      </section>}
      {screen === 'cms' && <section className="workspace-panel">
        <h1>Content review</h1><p>Editor creates and submits. A different Publisher checks the source and publishes.</p>
        <details><summary>Create a draft</summary><form onSubmit={event => {
          event.preventDefault(); void run(async () => { const draft = await contentApi.create(draftInput); setRevisionId(draft.revisionId); await loadReview(draft.revisionId); }, 'Draft saved.');
        }} className="workspace-form">
          {fields.map(field => <label key={field.key}>{field.label}
            {field.long ? <textarea required value={String(draftInput[field.key] ?? '')} onChange={event => setDraftInput({ ...draftInput, [field.key]: event.target.value })} />
              : <input required value={String(draftInput[field.key] ?? '')} onChange={event => setDraftInput({ ...draftInput, [field.key]: event.target.value })} />}
          </label>)}
          <label>Source kind <select value={draftInput.sourceKind} onChange={event => setDraftInput({ ...draftInput, sourceKind: event.target.value as CreatePair['sourceKind'] })}><option value="original">Original</option><option value="external">External</option></select></label>
          {draftInput.sourceKind === 'external' && <label>Source URL <input type="url" required value={draftInput.sourceUrl ?? ''} onChange={event => setDraftInput({ ...draftInput, sourceUrl: event.target.value })} /></label>}
          <button disabled={busy}>Save draft</button>
        </form></details>
        <div className="workspace-form"><label>Revision ID <input value={revisionId} onChange={event => setRevisionId(event.target.value)} /></label>
          <button disabled={busy || !revisionId} onClick={() => run(() => loadReview(), 'Revision loaded.')}>Load revision</button></div>
        <p role="status" aria-live="polite">{busy ? 'Working…' : notice}</p>
        {review && <div className="workspace-review"><PairView pair={review.pair} />
          <div className="workspace-card"><h2>Provenance and state</h2><p>Status: {review.draft.status} · Version: {review.draft.version}</p>
            <p>Source: {review.sourceKind} · {review.sourceAuthor}</p><p>License: {review.licenseCode}</p>
            {review.sourceUrl && <p><a href={review.sourceUrl} rel="noreferrer">Source page</a></p>}
            <div className="workspace-actions">
              {review.draft.status === 'draft' && <button disabled={busy} onClick={() => run(async () => { await contentApi.submit(review.draft); await loadReview(); }, 'Submitted for review.')}>Submit for review</button>}
              {review.draft.status === 'in_review' && <><label className="workspace-check"><input type="checkbox" checked={rightsConfirmed} onChange={event => setRightsConfirmed(event.target.checked)} />I checked source rights and attribution</label>
                <button disabled={busy || !rightsConfirmed} onClick={() => run(async () => { await contentApi.approve(review.draft, rightsConfirmed); await loadReview(); }, 'Approved.')}>Approve</button></>}
              {review.draft.status === 'approved' && <button disabled={busy} onClick={() => run(async () => { await contentApi.publish(review.draft); await loadReview(); }, 'Published.')}>Publish</button>}
            </div>
          </div></div>}
        <UnitRevisionReview />
      </section>}
    </main>
  </div>;
}
