import React from 'react';
import { createRoot } from 'react-dom/client';
import { Workspace } from '../Workspace';
import { authApi, AuthApiError } from '../features/auth/api';
import type { Profile, ProfileUpdate } from '../features/auth/types';
import '../styles.css';
import '../theme-paper.css';

if (!import.meta.env.DEV) throw new Error('Account fixture is available only in Vite dev mode.');

const initial = new URLSearchParams(location.search).get('profile') === 'saved';
history.replaceState(null, '', '/account?ui-fixture=1');
let serverProfile: Profile = {
  id: '00000000-0000-4000-8000-000000000013', email: 'fixture@example.invalid',
  knownLanguage: initial ? 'ja' : null, targetLanguage: initial ? 'en' : null,
  englishLevel: initial ? 'B1' : null, japaneseLevel: initial ? 'N4' : null,
  timezone: initial ? 'Asia/Ho_Chi_Minh' : null, dailyGoalMinutes: initial ? 25 : null,
  version: initial ? 3 : 0,
};
type Mode = 'ack' | 'stale' | 'uncertain' | 'logout-error';
let mode: Mode = 'ack';
const clone = () => ({ ...serverProfile });
authApi.login = async () => ({ accessToken: 'ui-fixture-only', expiresIn: 900 });
authApi.me = async () => clone();
authApi.updateMe = async (input: ProfileUpdate) => {
  if (mode === 'stale') {
    mode = 'ack';
    serverProfile = { ...serverProfile, version: serverProfile.version + 1 };
    throw new AuthApiError('STALE_PROFILE', 409);
  }
  serverProfile = { ...serverProfile, ...input, version: serverProfile.version + 1 };
  if (mode === 'uncertain') { mode = 'ack'; throw new Error('No ACK from UI fixture'); }
  return clone();
};
authApi.logout = async () => { if (mode === 'logout-error') throw new Error('No ACK from UI fixture'); };
authApi.register = async () => ({ status: 'accepted' });
authApi.resend = async () => ({ status: 'accepted' });
globalThis.fetch = async () => { throw new Error('UI fixture blocks backend fetch'); };

function Fixture() {
  return <><aside style={{ padding: '8px 20px', background: '#fff1e6', color: '#70391f', borderBottom: '1px solid #d7ad96' }}>
    <strong>UI fixture — no backend requests</strong>{' '}
    <label>Next response <select aria-label="Next response" defaultValue="ack" onChange={event => { mode = event.target.value as Mode; }}>
      <option value="ack">200 ACK</option><option value="stale">409 stale</option>
      <option value="uncertain">Network no ACK</option><option value="logout-error">Logout error</option>
    </select></label>
  </aside><Workspace /></>;
}

createRoot(document.getElementById('root')!).render(<React.StrictMode><Fixture /></React.StrictMode>);
