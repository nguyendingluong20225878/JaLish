import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { runInNewContext } from 'node:vm';

const listeners = new Map();
const entries = new Map([['/index.html', new Response('older shell')]]);
let cacheWritable = true;
let cacheAvailable = true;
const cache = {
  match: async key => entries.get(key)?.clone(),
  put: async (key, response) => {
    if (!cacheWritable) throw new Error('quota exceeded');
    entries.set(key, response.clone());
  },
};
let online = true;

runInNewContext(readFileSync(new URL('../public/service-worker.js', import.meta.url), 'utf8'), {
  URL,
  Response,
  caches: { open: async () => {
    if (!cacheAvailable) throw new Error('cache unavailable');
    return cache;
  } },
  fetch: async () => {
    if (!online) throw new Error('offline');
    return new Response('current dark shell', { status: 200 });
  },
  self: {
    location: { origin: 'http://127.0.0.1:5173' },
    addEventListener: (name, handler) => listeners.set(name, handler),
  },
});

async function navigate(path = '/') {
  let responsePromise;
  listeners.get('fetch')({
    request: { url: `http://127.0.0.1:5173${path}`, method: 'GET', mode: 'navigate' },
    respondWith: promise => { responsePromise = promise; },
  });
  assert.ok(responsePromise, 'navigation is handled by the service worker');
  return (await responsePromise).text();
}

assert.equal(await navigate(), 'current dark shell');
online = false;
assert.equal(await navigate('/unit'), 'current dark shell');
online = true;
cacheWritable = false;
assert.equal(await navigate('/lesson'), 'current dark shell');
cacheAvailable = false;
assert.equal(await navigate('/practice'), 'current dark shell');
console.log('PASS: online navigation refreshes offline shell and survives cache errors');
