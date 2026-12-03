import assert from 'node:assert/strict';
import test from 'node:test';
import { execFileSync, spawnSync } from 'node:child_process';
import { mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { formatFinding, scanCandidate } from './check-repo-secrets.mjs';

test('allows the documented example and ordinary source', () => {
  assert.deepEqual(scanCandidate('infra/.env.example', 'JALISH_DB_PASSWORD=local_demo_only'), []);
  assert.deepEqual(scanCandidate('src/example.js', 'const answer = 42;'), []);
});

test('blocks tracked private environment and key files', () => {
  assert.equal(scanCandidate('infra/.env', '')[0].kind, 'tracked private environment file');
  assert.equal(scanCandidate('config/.env.production', '')[0].kind, 'tracked private environment file');
  assert.equal(scanCandidate('keys/id_ed25519', '')[0].kind, 'tracked private key file');
});

test('finds recognizable credentials without printing their values', () => {
  const fakeToken = 'github_pat_' + 'A'.repeat(30);
  const findings = scanCandidate('src/config.js', `ordinary line\n${fakeToken}\n`);
  assert.equal(findings.length, 1);
  assert.equal(findings[0].line, 2);
  assert.equal(findings[0].kind, 'GitHub token');
  assert.doesNotMatch(formatFinding('src/config.js', findings[0]), /github_pat_/);
  assert.match(formatFinding('src/config.js', findings[0]), /src\/config\.js.*:2/);
});

test('detects a private key marker and AWS key ID in tracked content', () => {
  const marker = '-----BEGIN ' + 'PRIVATE KEY-----';
  assert.equal(scanCandidate('src/key.txt', marker)[0].kind, 'PEM private key');
  assert.equal(scanCandidate('src/config.txt', 'AKIA' + 'A'.repeat(16))[0].kind, 'AWS access key ID');
});

test('CLI rejects a tracked credential in an isolated Git repo without echoing it', () => {
  const root = mkdtempSync(path.join(tmpdir(), 'jalish-gate-'));
  try {
    execFileSync('git', ['init', '-q'], { cwd: root });
    const fakeToken = 'github_pat_' + 'B'.repeat(30);
    writeFileSync(path.join(root, '.env'), `TOKEN=${fakeToken}\n`);
    execFileSync('git', ['-c', 'core.autocrlf=false', 'add', '.env'], { cwd: root });
    const script = fileURLToPath(new URL('./check-repo-secrets.mjs', import.meta.url));
    const result = spawnSync(process.execPath, [script], { cwd: root, encoding: 'utf8' });
    assert.equal(result.status, 1);
    assert.equal(result.stderr.includes(fakeToken), false);
    assert.equal(result.stderr.includes('tracked private environment file'), true);
    assert.equal(result.stderr.includes('GitHub token'), true);
  } finally {
    // The target is the unique directory created above, inside the OS temp directory.
    if (path.dirname(root) === tmpdir() && path.basename(root).startsWith('jalish-gate-')) {
      rmSync(root, { recursive: true, force: true });
    }
  }
});
