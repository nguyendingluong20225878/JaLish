import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import '../theme-paper.css';
import './e3-prototype.css';

if (!import.meta.env.DEV) throw new Error('E3 prototype is available only in Vite dev mode.');
globalThis.fetch = async () => { throw new Error('E3 prototype blocks backend fetch'); };

type Step = 'account' | 'unit' | 'activity' | 'submitting' | 'unconfirmed' | 'result' | 'review' | 'loading' | 'empty' | 'error' | 'offline' | 'stale';
const options = [
  { id: 'a', text: 'わたしは アン です。' },
  { id: 'b', text: 'アンは わたし です。' },
  { id: 'c', text: 'わたしを アン です。' },
];

function Prototype() {
  const [step, setStep] = useState<Step>('account');
  const [selected, setSelected] = useState('');
  const [submittedOption, setSubmittedOption] = useState('');
  const [attemptId, setAttemptId] = useState('');
  const to = (next: Step) => setStep(next);
  const resetTrial = () => { setSelected(''); setSubmittedOption(''); setAttemptId(''); };
  const openLab = (next: Step) => { if (!(next === 'offline' && step === 'activity')) resetTrial(); to(next); };
  const submit = () => {
    if (!selected) return;
    setAttemptId(crypto.randomUUID());
    setSubmittedOption(selected);
    to('submitting');
  };
  return <main className="e3-shell">
    <header className="e3-header"><strong>JaLish</strong><span>E3 journey prototype</span></header>
    <aside className="e3-warning" role="note"><strong>Prototype content · not reviewed · not saved.</strong> No Auth, Content or demo API requests.</aside>
    <div className="e3-layout"><nav aria-label="Prototype screens"><strong>State lab</strong>
      {(['account', 'unit', 'activity', 'loading', 'empty', 'error', 'offline', 'stale'] as Step[]).map(item => <button key={item} type="button" disabled={step === 'submitting' || step === 'unconfirmed'} aria-current={step === item ? 'step' : undefined} onClick={() => openLab(item)}>{item}</button>)}
    </nav><section className="e3-card" aria-live="polite">
      {step === 'account' && <><p className="e3-kicker">01 / Account · simulated</p><h1>Japanese through English</h1><p>Imagine a saved English → 日本語 profile. English and Japanese levels are independent. No account is connected here.</p><button onClick={() => to('unit')}>Open Self-introduction</button></>}
      {step === 'unit' && <><p className="e3-kicker">02 / Unit · N5 sample</p><h1>Self-introduction</h1><p>Goal: introduce yourself using <span lang="ja">A は B です</span>.</p><p><strong>Example</strong><br /><span lang="ja">わたしは メイ です。</span><br />I am Mei.</p><button onClick={() => { resetTrial(); to('activity'); }}>Start one practice question</button></>}
      {step === 'activity' && <><p className="e3-kicker">03 / Practice · single choice</p><h1>Choose the introduction</h1><p>Which Japanese sentence means “I am An”?</p><fieldset><legend>Choose one answer</legend>{options.map(option => <label className="e3-option" key={option.id}><input type="radio" name="answer" checked={selected === option.id} onChange={() => setSelected(option.id)} /><span lang="ja">{option.text}</span></label>)}</fieldset><button disabled={!selected} onClick={submit}>Submit answer</button></>}
      {step === 'submitting' && <><p className="e3-kicker">04 / Submission · simulated</p><h1>Checking answer…</h1><p role="status">Prototype request prepared. No data has been sent or saved.</p><p>Attempt ID: <code>{attemptId}</code></p><div className="e3-actions"><button onClick={() => to('result')}>Simulate server ACK</button><button className="secondary" onClick={() => to('unconfirmed')}>Simulate no ACK</button></div></>}
      {step === 'unconfirmed' && <><p className="e3-kicker">04 / Submission · simulated</p><h1>Result not confirmed</h1><p role="alert">The request may have reached the server. Keep the same attempt ID and answer when retrying.</p><p>Attempt ID: <code>{attemptId}</code></p><button onClick={() => to('submitting')}>Retry with same attempt ID</button></>}
      {step === 'result' && <><p className="e3-kicker">04 / Result · simulated ACK</p><h1>{submittedOption === 'a' ? 'Correct' : 'Try this pattern again'}</h1><p>Answer: <span lang="ja">わたしは アン です。</span></p><p>“I” is the topic, marked by <span lang="ja">は</span>; <span lang="ja">です</span> closes the introduction.</p><p className="e3-small">Prototype only: no server result or progress was saved.</p><button onClick={() => to('review')}>Review the sentence</button></>}
      {step === 'review' && <><p className="e3-kicker">05 / Review · no schedule</p><h1>Read it once more</h1><p lang="ja" className="e3-japanese">わたしは アン です。</p><p>I am An. This is a review of this one prototype answer, not an FSRS card.</p><button onClick={() => { resetTrial(); to('unit'); }}>Back to unit</button></>}
      {step === 'loading' && <><h1>Loading state preview</h1><p role="status">A real app would request approved content here. This prototype makes no request.</p><button onClick={() => to('unit')}>Show prototype unit</button></>}
      {step === 'empty' && <><h1>Empty state preview</h1><p>Imagine this direction has no approved unit available yet.</p><button onClick={() => to('account')}>Back to Account preview</button></>}
      {step === 'error' && <><h1>Error state preview</h1><p role="alert">Imagine the service could not load the unit. No answer was saved.</p><button onClick={() => to('unit')}>Simulate retry</button></>}
      {step === 'offline' && <><h1>Offline state preview</h1><p role="alert">Imagine your connection is offline. {selected ? 'Your selected answer is still here, but it was not submitted.' : 'No new unit was loaded.'} Nothing was saved.</p><button onClick={() => to(selected ? 'activity' : 'unit')}>Simulate reconnect</button></>}
      {step === 'stale' && <><h1>Retired revision preview</h1><p role="alert">Imagine the revision is no longer available. Reload the unit before answering again.</p><button onClick={() => { resetTrial(); to('unit'); }}>Reload prototype unit</button></>}
    </section></div>
  </main>;
}

createRoot(document.getElementById('root')!).render(<React.StrictMode><Prototype /></React.StrictMode>);
