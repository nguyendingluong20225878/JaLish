import { useEffect, useRef, useState } from 'react';
import { api, ApiProblem } from './features/lesson/api';
import { previewAttempt, previewCards, previewUnit } from './features/lesson/demo';
import type { AttemptResult, Card, Direction, Unit } from './features/lesson/types';

type Stage = 'welcome' | 'home' | 'unit' | 'lesson' | 'practice' | 'result' | 'review';
type Mode = 'preview' | 'connected';
type PreviewState = 'normal' | 'loading' | 'offline' | 'empty' | 'error' | 'stale';

const previewViews: Record<Exclude<PreviewState, 'normal'>, { title: string; description: string; action: string }> = {
  loading: { title: 'Loading your unit…', description: 'Your lesson is being prepared. This is not an empty unit.', action: 'Return to flow' },
  offline: { title: 'You appear to be offline', description: 'Nothing was sent or marked saved. Reconnect before using the connected demo.', action: 'Return to flow' },
  empty: { title: 'Nothing due right now', description: 'You are caught up for now. Return to the unit and keep learning.', action: 'Back to unit' },
  error: { title: 'We could not load this screen', description: 'Check your connection and try loading it again.', action: 'Return to flow' },
  stale: { title: 'This card changed on another device', description: 'Reload the card and review it again. The earlier rating was not applied.', action: 'Return to flow' },
};

function message(error: unknown): string {
  if (error instanceof ApiProblem) {
    if (error.code === 'STALE_REVIEW') return 'This card changed on another device. Reload it and review again.';
    return error.message;
  }
  return 'Something went wrong. Retry.';
}

export function App() {
  const [stage, setStage] = useState<Stage>('welcome');
  const [mode, setMode] = useState<Mode>('preview');
  const [knownLevel, setKnownLevel] = useState('A2');
  const [unit, setUnit] = useState<Unit>(previewUnit);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [attempted, setAttempted] = useState(false);
  const [selected, setSelected] = useState('');
  const [attemptId, setAttemptId] = useState('');
  const [result, setResult] = useState<AttemptResult | null>(null);
  const [direction, setDirection] = useState<Direction>('en_to_ja');
  const [cards, setCards] = useState<Card[]>([]);
  const [cardIndex, setCardIndex] = useState(0);
  const [revealed, setRevealed] = useState(false);
  const [eventId, setEventId] = useState('');
  const [pendingRating, setPendingRating] = useState(0);
  const [reviewNotice, setReviewNotice] = useState('');
  const [previewState, setPreviewState] = useState<PreviewState>('normal');
  const mainRef = useRef<HTMLElement>(null);
  const reviewFrontRef = useRef<HTMLHeadingElement>(null);
  const reviewAnswerRef = useRef<HTMLParagraphElement>(null);
  const reviewEmptyRef = useRef<HTMLHeadingElement>(null);
  const card = cards[cardIndex];
  const navigationLocked = busy || !!attemptId || !!eventId;
  const previewView = previewState === 'normal' ? null : previewViews[previewState];

  function closePreviewState() {
    if (previewState === 'empty') setStage('unit');
    setPreviewState('normal');
  }

  useEffect(() => {
    document.title = `${stage === 'welcome' ? 'Start learning' : stage === 'result' ? 'Practice result' : stage[0].toUpperCase() + stage.slice(1)} · JaLish`;
    if (stage !== 'welcome') mainRef.current?.focus();
  }, [stage]);

  useEffect(() => {
    if (stage !== 'review') return;
    if (!card) reviewEmptyRef.current?.focus();
    else if (revealed) reviewAnswerRef.current?.focus();
    else reviewFrontRef.current?.focus();
  }, [stage, direction, cardIndex, revealed, card?.pairId]);

  function leaveUnconfirmed() {
    setAttemptId(''); setEventId(''); setPendingRating(0);
    setError(''); setReviewNotice(''); setRevealed(false);
    setStage('unit');
  }

  async function begin() {
    setBusy(true); setError('');
    try {
      if (mode === 'connected') {
        await api.start();
        await api.profile(knownLevel);
        const data = await api.unit();
        setUnit(data.unit);
        setAttempted(data.progress.attempted);
      } else {
        setUnit(previewUnit);
        setAttempted(false);
      }
      setSelected(''); setResult(null); setAttemptId('');
      setDirection('en_to_ja'); setCards([]); setCardIndex(0); setRevealed(false);
      setEventId(''); setPendingRating(0); setReviewNotice(''); setPreviewState('normal');
      setStage('home');
    } catch (cause) { setError(message(cause)); }
    finally { setBusy(false); }
  }

  async function submit() {
    if (!selected || busy) return;
    const id = attemptId || crypto.randomUUID();
    setAttemptId(id); setBusy(true); setError('');
    try {
      const answer = mode === 'preview' ? previewAttempt(selected) : await api.attempt(id, unit, selected);
      setResult(answer); setAttempted(true); setStage('result'); setAttemptId('');
    } catch (cause) { setError(message(cause)); }
    finally { setBusy(false); }
  }

  async function openReviews(next: Direction = direction) {
    if (navigationLocked) return;
    setBusy(true); setError(''); setReviewNotice(''); setRevealed(false); setEventId(''); setPendingRating(0);
    try {
      const nextCards = mode === 'preview' ? previewCards(next) : (await api.cards(next)).cards;
      setCards(nextCards); setCardIndex(0); setDirection(next); setStage('review');
    } catch (cause) { setError(message(cause)); }
    finally { setBusy(false); }
  }

  async function rate(rating: number) {
    if (!card || !revealed || busy) return;
    const id = eventId || crypto.randomUUID();
    setEventId(id); setPendingRating(rating); setBusy(true); setError('');
    try {
      if (mode === 'connected') await api.review(id, card, direction, rating);
      setReviewNotice(mode === 'connected' ? 'Review saved by the server.' : 'Preview response recorded in this screen only.');
      setCardIndex(index => index + 1); setRevealed(false); setEventId(''); setPendingRating(0);
    } catch (cause) {
      setError(message(cause));
      if (cause instanceof ApiProblem && cause.code === 'STALE_REVIEW') {
        setEventId(''); setPendingRating(0); setRevealed(false);
        try { const fresh = await api.cards(direction); setCards(fresh.cards); setCardIndex(0); }
        catch { setError('The card changed and we could not reload it. Retry loading reviews.'); }
      }
    } finally { setBusy(false); }
  }

  function speak() {
    if (!('speechSynthesis' in window)) { setError('Browser speech is unavailable. Read the transcript below.'); return; }
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(unit.listening.transcriptJa);
    utterance.lang = 'ja-JP'; utterance.rate = 0.85;
    window.speechSynthesis.speak(utterance);
  }

  const previewOverride = mode === 'preview' && previewState !== 'normal' && stage !== 'welcome';

  return <div className="app-shell">
    <header className="topbar">
      <button className="brand" onClick={() => { setStage('welcome'); setError(''); }} aria-label="JaLish start" disabled={navigationLocked}>
        <span className="brand-mark" aria-hidden="true">J<span>·</span></span><span>JaLish</span>
      </button>
      <div className="topbar-right"><a href="/account">Account</a><a href="/vocabulary">Vocabulary</a><span className="sample-tag">Sample unit</span><span className="top-direction">English <span aria-hidden="true">→</span> 日本語</span></div>
    </header>

    <main className="page-wrap" ref={mainRef} tabIndex={-1}>
      {stage !== 'welcome' && <div className="journey" aria-label="Learning journey">
        <span className={['home','unit'].includes(stage) ? 'active' : ''}>01 · Discover</span>
        <span className={['lesson','practice'].includes(stage) ? 'active' : ''}>02 · Learn</span>
        <span className={['result','review'].includes(stage) ? 'active' : ''}>03 · Recall</span>
      </div>}

      <div className="mode-status" role="status">
        <span className={mode === 'connected' ? 'status-dot connected' : 'status-dot'} />
        {mode === 'connected' ? 'Connected demo · saves to local PostgreSQL after confirmation' : 'Preview · not saved'}
      </div>

      {stage === 'welcome' && <div className="welcome-grid">
        <section className="intro-panel">
          <p className="eyebrow">N5 sample · Unit 01</p>
          <h1>Make your first introduction <em>in Japanese</em></h1>
          <p className="lead">Connect English meaning to Japanese in context. Learn a short pattern, try it, then recall it in both directions.</p>
          <div className="intro-note"><p>This is a prototype unit with original sample content. It is not a complete N5 course or a scored exam.</p></div>
          <div className="glyph-row" lang="ja" aria-hidden="true"><span>はじめまして</span><span>·</span><span>私は学生です。</span></div>
        </section>
        <section className="form-card" aria-labelledby="setup-title">
          <p className="step-label">Set up your path</p>
          <h2 id="setup-title">How would you like to learn?</h2>
          <div className="direction-choice selected"><span><strong>Japanese through English</strong><small>English → 日本語 · available in this demo</small></span><span className="check" aria-hidden="true">✓</span></div>
          <div className="direction-choice unavailable" aria-disabled="true"><span><strong>English through Japanese</strong><small>日本語 → English · separate program, coming later</small></span></div>
          <label className="field-label" htmlFor="known-level">Your English level <span>(self-reported)</span></label>
          <select id="known-level" value={knownLevel} onChange={event => setKnownLevel(event.target.value)}>
            <option value="A2">A2 · basic</option><option value="B1">B1 · intermediate</option><option value="B2">B2 · upper intermediate</option><option value="C1">C1 · advanced</option><option value="unknown">I am not sure</option>
          </select>
          <p className="level-note">Target Japanese level: <strong>N5</strong> · a starting point, not a certificate.</p>
          <fieldset className="mode-picker"><legend>Try this unit</legend>
            <label><input type="radio" name="mode" checked={mode === 'preview'} onChange={() => setMode('preview')} /> Clickable preview <small>no server needed</small></label>
            <label><input type="radio" name="mode" checked={mode === 'connected'} onChange={() => setMode('connected')} /> Connected demo <small>local API + database</small></label>
          </fieldset>
          <button className="primary-button full" onClick={begin} disabled={busy}>{busy ? 'Preparing your unit…' : 'Start learning'} <span aria-hidden="true">↗</span></button>
          {error && <p className="error-message" role="alert">{error}</p>}
        </section>
      </div>}

      {stage !== 'welcome' && <div className="content-shell">
        <aside className="side-panel">
          <p className="eyebrow">Your route</p>
          <h2>Japanese <br /><span>through English</span></h2>
          <div className="level-pill">N5 <span>sample path</span></div>
          <div className="side-progress"><div className="progress-label"><span>Unit practice</span><strong>{attempted ? '1 / 1' : '0 / 1'}</strong></div><div className="progress-track"><div style={{ width: attempted ? '100%' : '0%' }} /></div><small>Practice only; this is not a JLPT score.</small></div>
          <nav className="side-nav" aria-label="Unit navigation">
            <button className={stage === 'home' ? 'current' : ''} aria-current={stage === 'home' ? 'page' : undefined} onClick={() => setStage('home')} disabled={navigationLocked}>Overview <span aria-hidden="true">↗</span></button>
            <button className={stage === 'unit' ? 'current' : ''} aria-current={stage === 'unit' ? 'page' : undefined} onClick={() => setStage('unit')} disabled={navigationLocked}>Unit 01 <span aria-hidden="true">↗</span></button>
            <button className={['lesson','practice','result'].includes(stage) ? 'current' : ''} aria-current={['lesson','practice','result'].includes(stage) ? 'page' : undefined} onClick={() => setStage('lesson')} disabled={navigationLocked}>The lesson <span aria-hidden="true">↗</span></button>
            <button className={stage === 'review' ? 'current' : ''} aria-current={stage === 'review' ? 'page' : undefined} onClick={() => openReviews()} disabled={!attempted || navigationLocked}>Review cards <span aria-hidden="true">↗</span></button>
          </nav>
          {(attemptId || eventId) && !busy && error && <p className="pending-note" role="status">Resolve the unconfirmed {eventId ? 'review' : 'answer'} before changing screens.</p>}
          <p className="side-foot">One meaning at a time.<br />Two directions to remember.</p>
        </aside>

        <div className="main-panel">
          {previewOverride && previewView ? <section className="state-panel" role="status">
            <p className="eyebrow">Interface state preview</p>
            <h1>{previewView.title}</h1>
            <p>{previewView.description}</p>
            <button className="secondary-button" onClick={closePreviewState}>{previewView.action}</button>
          </section> : <>
            {stage === 'home' && <section>
              <p className="eyebrow">Your study path · Unit 01</p>
              <h1 className="page-title">Your path starts with <em>hello</em></h1>
              <p className="body-lead">A short unit about saying who you are. Use English as your bridge to Japanese, then practice recall both ways.</p>
              <div className="hero-card"><div><span className="card-overline">Next · N5 sample</span><h2>{unit.title}</h2><p>{unit.objective}</p><button className="primary-button" onClick={() => setStage('unit')}>Explore this unit <span aria-hidden="true">→</span></button></div><div className="hero-japanese" lang="ja">はじめ<br />まして<span>。</span></div></div>
              <div className="mini-grid"><div><strong>01</strong><span>Unit in this sample</span></div><div><strong>02</strong><span>Meanings in context</span></div><div><strong>{attempted ? '01' : '00'}</strong><span>Practice attempted</span></div></div>
            </section>}

            {stage === 'unit' && <section>
              <p className="eyebrow">Unit 01 · N5 sample</p><h1 className="page-title">{unit.title}<span className="jp-title" lang="ja">自己紹介</span></h1>
              <p className="body-lead">{unit.objective}</p>
              <div className="objective-box"><div><strong>By the end of this unit</strong><p>Recognize student and teacher in context. Build a polite “I am…” sentence and recall one meaning in each direction.</p></div></div>
              <div className="section-heading"><h2>Your route through the unit</h2><span>About 5 min</span></div>
              <div className="route-list"><div><span>01</span><div><strong>Learn in context</strong><p>Vocabulary, a grammar pattern, a short reading and a listening mock with transcript.</p></div><span>→</span></div><div><span>02</span><div><strong>Try one question</strong><p>Choose an answer, then see feedback after submitting.</p></div><span>→</span></div><div><span>03</span><div><strong>Recall both ways</strong><p>Reveal each card before rating your recall.</p></div><span>→</span></div></div>
              <button className="primary-button" onClick={() => setStage('lesson')}>Begin lesson <span aria-hidden="true">→</span></button>
            </section>}

            {stage === 'lesson' && <section>
              <p className="eyebrow">Unit 01 · Lesson</p><h1 className="page-title">Meet the meaning</h1><p className="body-lead">Notice the role each word plays in the sentence. These are specific meanings, not word-for-word swaps.</p>
              <div className="section-heading"><h2>Words in context</h2><span>01 / 04</span></div>
              <div className="vocab-grid">{unit.pairs.map(pair => <article className="vocab-card" key={pair.id}><span className="card-overline">English sense</span><h3>{pair.senseEn}</h3><div className="japanese-word" lang="ja">{pair.displayJa}<small>{pair.readingJa}</small></div><p>{pair.contextEn}<br /><span lang="ja">{pair.contextJa}</span></p></article>)}</div>
              <div className="section-heading"><h2>A useful pattern</h2><span>02 / 04</span></div><div className="lesson-block"><div className="pattern" lang="ja">{unit.grammar.pattern}</div><p>{unit.grammar.note}</p><blockquote>{unit.grammar.exampleEn}<br /><span lang="ja">{unit.grammar.exampleJa}</span></blockquote></div>
              <div className="section-heading"><h2>Read it</h2><span>03 / 04</span></div><div className="lesson-block"><p className="large-japanese" lang="ja">{unit.reading.textJa}</p><p>{unit.reading.textEn}</p></div>
              <div className="section-heading"><h2>Listen or read</h2><span>04 / 04</span></div><div className="lesson-block"><p>Optional browser speech mock. The transcript is always available; this does not count as a completed listening activity.</p><button className="secondary-button" onClick={speak}>Play browser speech</button><details><summary>Show transcript</summary><p className="large-japanese" lang="ja">{unit.listening.transcriptJa}</p><p>{unit.listening.transcriptEn}</p></details></div>
              <button className="primary-button" onClick={() => setStage('practice')}>Try the question <span aria-hidden="true">→</span></button>
            </section>}

            {stage === 'practice' && <section>
              <p className="eyebrow">Unit 01 · Practice</p><h1 className="page-title">Choose in context</h1><p className="body-lead">One sample question. Feedback appears after you submit.</p>
              <div className="question-card"><span className="card-overline">Question 01 of 01</span><h2>{unit.question.prompt}</h2><fieldset><legend className="sr-only">Choose one Japanese sentence</legend>{unit.question.options.map((option, index) => <label className={`option ${selected === option.id ? 'chosen' : ''}`} key={option.id}><input type="radio" name="answer" checked={selected === option.id} disabled={!!attemptId || busy} onChange={() => setSelected(option.id)} /><span className="option-letter">{String.fromCharCode(65 + index)}</span><span lang="ja">{option.label}</span></label>)}</fieldset></div>
              {error && <p className="error-message" role="alert">{error}</p>}
              {attemptId && error && <div className="unconfirmed-panel"><p>We could not confirm this answer. It may already have reached the server. Retry with the same submission, or leave without a confirmed result.</p><button className="text-button" onClick={leaveUnconfirmed}>Leave without confirmation</button></div>}
              <div className="action-row"><button className="text-button" onClick={() => setStage('lesson')} disabled={navigationLocked}>← Back to lesson</button><button className="primary-button" onClick={submit} disabled={!selected || busy}>{busy ? 'Checking answer…' : attemptId ? 'Retry submission' : 'Submit answer'} <span aria-hidden="true">→</span></button></div>
            </section>}

            {stage === 'result' && result && <section>
              <p className="eyebrow">Unit 01 · Result</p><div className={`result-symbol ${result.correct ? 'correct' : 'incorrect'}`} aria-hidden="true">{result.correct ? '✓' : '↗'}</div><h1 className="page-title">{result.correct ? 'That is right' : 'Good try. Look again'}</h1><p className="body-lead">{mode === 'connected' ? 'Your practice attempt was saved by the server.' : 'Preview feedback only · not saved.'}</p>
              <div className="feedback-card"><span className="card-overline">Answer and reason</span><p className="large-japanese" lang="ja">{unit.question.options.find(o => o.id === result.correctOptionId)?.label}</p><p>{result.explanation}</p></div>
              <p className="save-note">This practice result is not a JLPT score or proof of mastery.</p>
              <div className="action-row"><button className="secondary-button" onClick={() => { setSelected(''); setResult(null); setStage('practice'); }}>Try again</button><button className="primary-button" onClick={() => openReviews()}>Review both directions <span aria-hidden="true">→</span></button></div>
            </section>}

            {stage === 'review' && <section>
              <p className="eyebrow">Unit 01 · Review</p><h1 className="page-title">Recall it both ways</h1><p className="body-lead">Think of the meaning first. Reveal the answer, then choose how well you recalled it.</p>
              <div className="direction-tabs" role="group" aria-label="Review direction"><button className={direction === 'en_to_ja' ? 'selected' : ''} aria-pressed={direction === 'en_to_ja'} onClick={() => openReviews('en_to_ja')} disabled={navigationLocked}>English → 日本語</button><button className={direction === 'ja_to_en' ? 'selected' : ''} aria-pressed={direction === 'ja_to_en'} onClick={() => openReviews('ja_to_en')} disabled={navigationLocked}>日本語 → English</button></div>
              {reviewNotice && <p className="success-message" role="status">{reviewNotice}</p>}
              {error && <p className="error-message" role="alert">{error}</p>}
              {card ? <div className="review-card"><div className="review-card-top"><span>Meaning {cardIndex + 1} / {cards.length}</span><span>{direction === 'en_to_ja' ? 'EN → JA' : 'JA → EN'}</span></div><span className="card-overline">In context</span><h2 ref={reviewFrontRef} tabIndex={-1} lang={direction === 'ja_to_en' ? 'ja' : 'en'}>{card.front}</h2><p className="review-context" lang={direction === 'ja_to_en' ? 'ja' : 'en'}>{card.context}</p>
                {!revealed ? <button className="primary-button" onClick={() => setRevealed(true)}>Reveal answer <span aria-hidden="true">↓</span></button> : <div className="reveal-area"><span className="card-overline">The answer</span><p className="answer" ref={reviewAnswerRef} tabIndex={-1} lang={direction === 'en_to_ja' ? 'ja' : 'en'} aria-label={direction === 'en_to_ja' ? `${card.answer} ${card.reading}` : card.answer}>{card.answer}</p>{direction === 'en_to_ja' && <p className="reading" lang="ja">{card.reading}</p>}<p>How well did you remember?</p><div className="rating-grid">{(['Again','Hard','Good','Easy'] as const).map((label,index) => <button key={label} disabled={busy || (!!eventId && pendingRating !== index+1)} onClick={() => rate(index+1)}><strong>{label}</strong><small>{['Forgot it','Needed help','Recalled it','Instant recall'][index]}</small></button>)}</div>{busy && <p className="save-note" role="status">Saving your review…</p>}{eventId && error && pendingRating > 0 && <div className="unconfirmed-panel"><p>We could not confirm this review. It may already have reached the server. Retry the same rating, or leave without a confirmed result.</p><button className="secondary-button retry-rating" onClick={() => rate(pendingRating)} disabled={busy}>Retry the same review</button><button className="text-button" onClick={leaveUnconfirmed}>Leave without confirmation</button></div>}</div>}
              </div> : <div className="empty-card"><h2 ref={reviewEmptyRef} tabIndex={-1}>No cards due in this direction</h2><p>{mode === 'preview' ? 'You reached the end of this preview stack.' : 'Your saved cards will return when they are due.'}</p><button className="secondary-button" onClick={() => setStage('unit')}>Back to unit</button></div>}
            </section>}
          </>}
          {mode === 'preview' && <details className="state-lab"><summary>Preview other interface states</summary><div role="group" aria-label="Preview state">{(['normal','loading','offline','empty','error','stale'] as const).map(state => <button key={state} onClick={() => setPreviewState(state)} aria-pressed={previewState === state}>{state}</button>)}</div></details>}
        </div>
      </div>}
    </main>
    <footer className="footer"><span>JaLish / Japanese through English</span><span>Prototype content · not a complete N5 course</span></footer>
  </div>;
}
