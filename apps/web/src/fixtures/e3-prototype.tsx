import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import '../theme-paper.css';
import './e3-prototype.css';

if (!import.meta.env.DEV) throw new Error('E3 prototype is available only in Vite dev mode.');
globalThis.fetch = async () => { throw new Error('E3 prototype blocks backend fetch'); };

type Step = 'account' | 'unit' | 'activity' | 'unconfirmed' | 'result' | 'review' | 'loading' | 'empty' | 'offline' | 'stale';
const options = [
  { id: 'a', text: 'わたしは アン です。' },
  { id: 'b', text: 'アンは わたし です。' },
  { id: 'c', text: 'わたしを アン です。' },
];

function Prototype() {
  const [step, setStep] = useState<Step>('account');
  const [selected, setSelected] = useState('');
  const [attemptId, setAttemptId] = useState('');
  const [ack, setAck] = useState(true);
  const to = (next: Step) => setStep(next);
  const submit = () => {
    setAttemptId(current => current || crypto.randomUUID());
    setStep(ack ? 'result' : 'unconfirmed');
  };
  return <main className="e3-shell">
    <header className="e3-header"><a href="/account">JaLish</a><span>E3 journey prototype</span></header>
    <aside className="e3-warning" role="note"><strong>Prototype content · not reviewed · not saved.</strong> No Auth, Content or demo API requests.</aside>
    <div className="e3-layout"><nav aria-label="Prototype screens"><strong>State lab</strong>
      {(['account', 'unit', 'activity', 'loading', 'empty', 'offline', 'stale'] as Step[]).map(item => <button key={item} type="button" disabled={step === 'unconfirmed'} aria-current={step === item ? 'step' : undefined} onClick={() => to(item)}>{item}</button>)}
    </nav><section className="e3-card" aria-live="polite">
      {step === 'account' && <><p className="e3-kicker">01 / Account</p><h1>Japanese through English</h1><p>Your profile is saved. English and Japanese levels are independent; this prototype assumes English → 日本語.</p><button onClick={() => to('unit')}>Open Self-introduction</button></>}
      {step === 'unit' && <><p className="e3-kicker">02 / Unit · N5 sample</p><h1>Self-introduction</h1><p>Goal: introduce yourself using <span lang="ja">A は B です</span>.</p><p><strong>Example</strong><br /><span lang="ja">わたしは メイ です。</span><br />I am Mei.</p><button onClick={() => to('activity')}>Start one practice question</button></>}
      {step === 'activity' && <><p className="e3-kicker">03 / Practice · single choice</p><h1>Choose the introduction</h1><p>Which Japanese sentence means “I am An”?</p><fieldset><legend>Choose one answer</legend>{options.map(option => <label className="e3-option" key={option.id}><input type="radio" name="answer" checked={selected === option.id} onChange={() => setSelected(option.id)} /><span lang="ja">{option.text}</span></label>)}</fieldset><label className="e3-toggle"><input type="checkbox" checked={!ack} onChange={event => setAck(!event.target.checked)} /> Simulate no server ACK</label><button disabled={!selected} onClick={submit}>Submit answer</button></>}
      {step === 'unconfirmed' && <><p className="e3-kicker">04 / Submission</p><h1>Result not confirmed</h1><p role="alert">The request may have reached the server. Keep the same attempt ID and answer when retrying.</p><p>Prototype attempt ID: <code>{attemptId}</code></p><button onClick={() => to('result')}>Simulate retry with same ID and ACK</button></>}
      {step === 'result' && <><p className="e3-kicker">04 / Result · simulated ACK</p><h1>{selected === 'a' ? 'Correct' : 'Try this pattern again'}</h1><p>Answer: <span lang="ja">わたしは アン です。</span></p><p>“I” is the topic, marked by <span lang="ja">は</span>; <span lang="ja">です</span> closes the introduction.</p><p className="e3-small">Prototype only: no server result or progress was saved.</p><button onClick={() => to('review')}>Review the sentence</button></>}
      {step === 'review' && <><p className="e3-kicker">05 / Review · no schedule</p><h1>Read it once more</h1><p lang="ja" className="e3-japanese">わたしは アン です。</p><p>I am An. This is a review of this one prototype answer, not an FSRS card.</p><button onClick={() => { setSelected(''); setAttemptId(''); to('unit'); }}>Back to unit</button></>}
      {step === 'loading' && <><h1>Loading the unit</h1><p role="status">Waiting for published content…</p><button onClick={() => to('unit')}>Show prototype unit</button></>}
      {step === 'empty' && <><h1>No published unit yet</h1><p>This learning direction has no approved unit available.</p><button onClick={() => to('account')}>Back to Account</button></>}
      {step === 'offline' && <><h1>You appear to be offline</h1><p role="alert">No new unit was loaded; no answer was saved.</p><button onClick={() => to('unit')}>Try loading again</button></>}
      {step === 'stale' && <><h1>This activity changed</h1><p role="alert">The revision is no longer available. Reload the unit before answering again.</p><button onClick={() => { setSelected(''); setAttemptId(''); to('unit'); }}>Reload unit</button></>}
    </section></div>
  </main>;
}

createRoot(document.getElementById('root')!).render(<React.StrictMode><Prototype /></React.StrictMode>);
