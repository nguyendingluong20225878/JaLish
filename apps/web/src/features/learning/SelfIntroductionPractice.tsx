import { useCallback, useEffect, useRef, useState } from 'react';
import type { ReactNode } from 'react';
import { authApi, AuthApiError } from '../auth/api';
import { learningUnitApi } from './api';
import type { LearningAttemptResult, SelfIntroductionUnit } from './api';
import { clearPendingAttempt, loadPendingAttempt, savePendingAttempt } from './pendingAttempt';
import type { PendingAttempt } from './pendingAttempt';
import { MixedLanguageText } from './MixedLanguageText';
import '../../learning.css';

type View =
  | { kind: 'loading' }
  | { kind: 'signed_out' }
  | { kind: 'profile_needed'; code: string }
  | { kind: 'unavailable' }
  | { kind: 'load_error'; offline: boolean }
  | { kind: 'unit' }
  | { kind: 'activity'; offlineNotice: boolean }
  | { kind: 'submitting'; pending: PendingAttempt }
  | { kind: 'unconfirmed'; pending: PendingAttempt; offline: boolean }
  | { kind: 'conflict'; reason: 'stale' | 'retired' | 'changed' }
  | { kind: 'result'; pending: PendingAttempt; result: LearningAttemptResult }
  | { kind: 'review'; pending: PendingAttempt; result: LearningAttemptResult };

const offline = () => typeof navigator !== 'undefined' && navigator.onLine === false;

function Heading({ children, focusKey }: { children: ReactNode; focusKey: string }) {
  const ref = useRef<HTMLHeadingElement>(null);
  // Move focus to the new screen's heading so keyboard and screen reader users follow the state change.
  useEffect(() => { ref.current?.focus(); }, [focusKey]);
  return <h1 ref={ref} id="learn-title" tabIndex={-1} className="learn-heading">{children}</h1>;
}

function OptionList({ options, selected, disabled, onSelect, legend }: {
  options: { id: string; text: string }[]; selected: string; disabled: boolean;
  onSelect?: (id: string) => void; legend: string;
}) {
  return <fieldset className="learn-options" disabled={disabled}>
    <legend>{legend}</legend>
    {options.map(option => <label key={option.id} className="learn-option">
      <input type="radio" name="self-introduction-answer" value={option.id} checked={selected === option.id} disabled={disabled}
        onChange={() => onSelect?.(option.id)} />
      <span lang="ja">{option.text}</span>
    </label>)}
  </fieldset>;
}

export function SelfIntroductionPractice() {
  const [view, setView] = useState<View>({ kind: 'loading' });
  const [unit, setUnit] = useState<SelfIntroductionUnit | null>(null);
  const [userId, setUserId] = useState('');
  const [selected, setSelected] = useState('');

  const load = useCallback(async (next: 'unit' | 'activity' = 'unit') => {
    setView({ kind: 'loading' }); setSelected('');
    try {
      const profile = await authApi.me();
      const pending = loadPendingAttempt(profile.id);
      // The current unit may be unavailable even when the server can replay this attempt.
      if (pending) {
        setView({ kind: 'unconfirmed', pending, offline: offline() });
        return;
      }
      const loaded = await learningUnitApi.selfIntroduction();
      setUserId(profile.id); setUnit(loaded);
      setView(next === 'activity' ? { kind: 'activity', offlineNotice: false } : { kind: 'unit' });
    } catch (error) {
      if (error instanceof AuthApiError && error.status === 401) setView({ kind: 'signed_out' });
      else if (error instanceof AuthApiError && error.status === 403) setView({ kind: 'profile_needed', code: error.code });
      else if (error instanceof AuthApiError && error.status === 404) setView({ kind: 'unavailable' });
      else setView({ kind: 'load_error', offline: offline() });
    }
  }, []);

  useEffect(() => { void load(); }, [load]);

  async function send(pending: PendingAttempt) {
    // Persist before the request: a reload while the outcome is unknown must retry this exact attempt.
    savePendingAttempt(pending);
    setView({ kind: 'submitting', pending });
    try {
      const result = await learningUnitApi.submitAttempt(pending.activityId, pending.request);
      clearPendingAttempt();
      setUnit(current => current && { ...current, progress: { ...result.progress, persisted: true } });
      setView({ kind: 'result', pending, result });
    } catch (error) {
      if (error instanceof AuthApiError && error.status === 409) { clearPendingAttempt(); setView({ kind: 'conflict', reason: 'stale' }); }
      else if (error instanceof AuthApiError && error.status === 410) { clearPendingAttempt(); setView({ kind: 'conflict', reason: 'retired' }); }
      else if (error instanceof AuthApiError && (error.status === 400 || error.status === 404)) {
        clearPendingAttempt(); setView({ kind: 'conflict', reason: 'changed' });
      }
      else if (error instanceof AuthApiError && error.status === 401) setView({ kind: 'signed_out' });
      else if (error instanceof AuthApiError && error.status === 403) setView({ kind: 'profile_needed', code: error.code });
      // 503, timeout or lost response: the server may have committed. Keep the same ID for retry.
      else setView({ kind: 'unconfirmed', pending, offline: offline() });
    }
  }

  function submit() {
    if (!unit || !selected) return;
    if (offline()) { setView({ kind: 'activity', offlineNotice: true }); return; }
    const activity = unit.activity;
    void send({
      schema: 1, userId, activityId: activity.activityId, prompt: activity.prompt,
      options: activity.options.map(option => ({ id: option.id, text: option.text })),
      request: {
        attemptId: crypto.randomUUID(), unitRevisionId: unit.unitRevisionId,
        activityRevisionId: activity.activityRevisionId, pairRevisionId: activity.pairRevisionId,
        selectedOptionId: selected, baseVersion: unit.progress.version,
      },
    });
  }

  function discard() {
    clearPendingAttempt();
    void load();
  }

  const progressText = unit?.progress.persisted
    ? `In progress · ${unit.progress.version} saved practice ${unit.progress.version === 1 ? 'attempt' : 'attempts'}`
    : 'Not started · nothing saved yet';

  return <section className="workspace-panel learn" aria-labelledby="learn-title">
    <p className="learn-direction">English → <span lang="ja">日本語</span> · Practice</p>
    {view.kind === 'loading' && <>
      <Heading focusKey="loading">Loading your unit</Heading>
      <p role="status">Loading the published Self-introduction unit…</p>
    </>}

    {view.kind === 'signed_out' && <>
      <Heading focusKey="signed_out">Sign in to practise</Heading>
      <p role="alert">Your session has ended or you are not signed in.</p>
      <p><a href="/account">Go to Account to sign in</a></p>
    </>}

    {view.kind === 'profile_needed' && <>
      <Heading focusKey="profile_needed">Your learning profile is needed</Heading>
      <p role="alert">{view.code === 'DIRECTION_UNAVAILABLE'
        ? 'This unit is for learning Japanese through English. Your saved profile uses another direction.'
        : view.code === 'PROFILE_INCOMPLETE'
          ? <>Save your learning profile with English → <span lang="ja">日本語</span> before starting this unit.</>
          : 'This account cannot open learner units.'}</p>
      <p><a href="/account">Open Account</a></p>
    </>}

    {view.kind === 'unavailable' && <>
      <Heading focusKey="unavailable">No reviewed unit yet</Heading>
      <p role="status">The Self-introduction unit has not been reviewed and published yet, so there is nothing to practise here.</p>
      <p><a href="/account">Back to Account</a></p>
    </>}

    {view.kind === 'load_error' && <>
      <Heading focusKey="load_error">{view.offline ? 'You are offline' : 'The unit could not be loaded'}</Heading>
      <p role="alert">{view.offline ? 'Connect to the internet, then try again.' : 'The service did not respond. Try again in a moment.'}</p>
      <div className="workspace-actions"><button onClick={() => void load()}>Try again</button></div>
    </>}

    {view.kind === 'unit' && unit && <>
      <Heading focusKey="unit"><MixedLanguageText text={unit.titleEn} /></Heading>
      <p className="learn-objective"><MixedLanguageText text={unit.objectiveEn} /></p>
      <p className="learn-progress">{progressText}</p>
      <div className="workspace-actions"><button onClick={() => setView({ kind: 'activity', offlineNotice: false })}>Start practice</button></div>
    </>}

    {view.kind === 'activity' && unit && <form onSubmit={event => { event.preventDefault(); submit(); }}>
      <Heading focusKey="activity"><MixedLanguageText text={unit.titleEn} /></Heading>
      <p className="learn-prompt" id="learn-prompt"><MixedLanguageText text={unit.activity.prompt} /></p>
      <OptionList legend="Choose one answer" options={unit.activity.options} selected={selected}
        disabled={false} onSelect={setSelected} />
      {view.offlineNotice && <p role="alert" className="learn-notice">You are offline. Your choice is kept; submit again when you are back online.</p>}
      <div className="workspace-actions"><button type="submit" disabled={!selected}>Submit answer</button></div>
      {unit.activity.attribution.length > 0 && <details className="learn-credits"><summary>Credits</summary>
        <ul>{unit.activity.attribution.map(item => <li key={item.componentKey}><MixedLanguageText text={item.text} /></li>)}</ul></details>}
    </form>}

    {(view.kind === 'submitting' || view.kind === 'unconfirmed') && <>
      <Heading focusKey={view.kind}>{view.kind === 'submitting' ? 'Saving your answer' : 'Not confirmed yet'}</Heading>
      <p className="learn-prompt"><MixedLanguageText text={view.pending.prompt} /></p>
      <OptionList legend="Your submitted answer" options={view.pending.options}
        selected={view.pending.request.selectedOptionId} disabled />
      {view.kind === 'submitting'
        ? <p role="status">Saving your answer… The result appears after the server confirms it.</p>
        : <>
          <p role="alert" className="learn-notice">{view.offline
            ? 'You are offline. We could not confirm whether your answer was saved. Retry when you are back online; it will be checked, not counted twice.'
            : 'We could not confirm whether your answer was saved. Retry to check; it will not be counted twice.'}</p>
          <div className="workspace-actions">
            <button onClick={() => void send(view.pending)}>Retry to check</button>
            <button className="workspace-secondary" onClick={discard}>Discard this attempt</button>
          </div>
          <p className="learn-small">Discarding only removes this browser’s retry record. If the server already saved the answer, it stays in your progress.</p>
        </>}
    </>}

    {view.kind === 'conflict' && <>
      <Heading focusKey="conflict">{view.reason === 'retired' ? 'This question has changed' : 'Your progress changed'}</Heading>
      <p role="alert">{view.reason === 'stale'
        ? 'Your progress was updated in another tab or device, so this answer was not saved. Reload the unit and answer again.'
        : view.reason === 'retired'
          ? 'This version of the question is no longer available, so this answer was not saved. Reload the unit to see the current version.'
          : 'This question no longer matches the current unit, so this answer was not saved. Reload the unit and answer again.'}</p>
      <div className="workspace-actions"><button onClick={() => void load('activity')}>Reload the unit</button></div>
    </>}

    {(view.kind === 'result' || view.kind === 'review') && (() => {
      const { pending, result } = view;
      const correctText = pending.options.find(option => option.id === result.correctOptionId)?.text ?? '';
      const chosenText = pending.options.find(option => option.id === pending.request.selectedOptionId)?.text ?? '';
      const saved = <p className="learn-progress" role="status">Practice saved by the server · In progress
        ({result.progress.version} saved practice {result.progress.version === 1 ? 'attempt' : 'attempts'}). This is practice, not unit completion or mastery.</p>;
      if (view.kind === 'result') return <>
        <Heading focusKey="result">{result.correct ? 'Correct' : 'Not quite'}</Heading>
        <p className={`learn-verdict ${result.correct ? 'is-correct' : 'is-incorrect'}`}>
          <span aria-hidden="true">{result.correct ? '✓' : '↻'}</span>
          {result.correct ? ' Your answer is correct.' : ' Your answer is not the expected one.'}</p>
        <p>Correct answer: <span lang="ja" className="learn-ja">{correctText}</span></p>
        <p><MixedLanguageText text={result.explanationEn} /></p>
        {saved}
        <div className="workspace-actions"><button onClick={() => setView({ kind: 'review', pending, result })}>Review this question</button></div>
      </>;
      return <>
        <Heading focusKey="review">Review</Heading>
        <p className="learn-prompt"><MixedLanguageText text={pending.prompt} /></p>
        <ul className="learn-review">{pending.options.map(option => <li key={option.id}>
          <span lang="ja" className="learn-ja">{option.text}</span>
          {option.id === result.correctOptionId && <strong> Correct answer</strong>}
          {option.id === pending.request.selectedOptionId && <em> Your answer</em>}
        </li>)}</ul>
        {chosenText && <p className="learn-small">You chose: <span lang="ja">{chosenText}</span></p>}
        <p><MixedLanguageText text={result.explanationEn} /></p>
        {saved}
        <div className="workspace-actions"><button onClick={() => void load('activity')}>Practise again</button></div>
      </>;
    })()}
  </section>;
}
