import { existsSync, mkdtempSync, rmdirSync, unlinkSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, resolve } from 'node:path';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const composeFile = join(root, 'infra', 'compose.yaml');
const dockerFallback = join(process.env.LOCALAPPDATA ?? '', 'Programs', 'DockerDesktop', 'resources', 'bin', 'docker.exe');
const docker = process.env.JALISH_DOCKER_COMMAND || (process.platform === 'win32' && existsSync(dockerFallback) ? dockerFallback : 'docker');
const tempDir = mkdtempSync(join(tmpdir(), 'jalish-compose-env-'));
const emptyEnvFile = join(tempDir, 'empty.env');

function check(key) {
  const env = { ...process.env };
  if (key === undefined) delete env.JALISH_OUTBOX_KEY;
  else env.JALISH_OUTBOX_KEY = key;
  return spawnSync(docker, ['compose', '--env-file', emptyEnvFile, '-f', composeFile, 'config', '--quiet'], {
    cwd: root,
    env,
    encoding: 'utf8',
    timeout: 30_000,
  });
}

try {
  writeFileSync(emptyEnvFile, '');
  const missing = check(undefined);
  if (missing.error) throw new Error(`Docker Compose CLI unavailable (${missing.error.code ?? 'execution error'}).`);
  if (missing.status === 0 || !missing.stderr.includes('JALISH_OUTBOX_KEY')) {
    throw new Error(`Missing JALISH_OUTBOX_KEY was not rejected with its variable name (exit ${missing.status ?? 'unknown'}).`);
  }

  const syntheticKey = Buffer.alloc(32, 7).toString('base64');
  const valid = check(syntheticKey);
  if (valid.error || valid.status !== 0) {
    throw new Error(`Compose did not accept a synthetic JALISH_OUTBOX_KEY (exit ${valid.status ?? 'unknown'}).`);
  }
  console.log('PASS Compose requires JALISH_OUTBOX_KEY and accepts a synthetic key.');
} catch (error) {
  console.error(`FAIL ${error.message} Check Docker Compose availability and infra/compose.yaml variable interpolation.`);
  process.exitCode = 1;
} finally {
  if (existsSync(emptyEnvFile)) unlinkSync(emptyEnvFile);
  rmdirSync(tempDir);
}
