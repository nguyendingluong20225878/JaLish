import { execFileSync } from 'node:child_process';
import { lstatSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const tokenPatterns = [
  ['GitHub token', /(?:gh[pousr]_[A-Za-z0-9_]{20,}|github_pat_[A-Za-z0-9_]{20,})/],
  ['AWS access key ID', /AKIA[0-9A-Z]{16}/],
  ['Slack token', /xox[baprs]-[A-Za-z0-9-]{20,}/],
  ['Google API key', /AIza[0-9A-Za-z_-]{35}/],
  ['Stripe secret key', /sk_(?:live|test)_[A-Za-z0-9]{20,}/],
  ['PEM private key', /-----BEGIN (?:RSA |EC |OPENSSH |DSA |ENCRYPTED )?PRIVATE KEY-----/],
];

export function scanCandidate(relativePath, content) {
  const normalized = relativePath.replaceAll('\\', '/');
  const name = path.posix.basename(normalized);
  const findings = [];
  if ((name === '.env' || name.startsWith('.env.')) && name !== '.env.example') {
    findings.push({ kind: 'tracked private environment file', line: null });
  }
  if (/^(?:id_(?:rsa|ed25519|ecdsa)|[^/]+\.(?:key|p12|pfx))$/i.test(name)) {
    findings.push({ kind: 'tracked private key file', line: null });
  }
  const bytes = Buffer.isBuffer(content) ? content : Buffer.from(content);
  if (bytes.includes(0)) return findings;
  const lines = bytes.toString('utf8').split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    for (const [kind, pattern] of tokenPatterns) {
      if (pattern.test(lines[i])) findings.push({ kind, line: i + 1 });
    }
  }
  return findings;
}

export function formatFinding(relativePath, finding) {
  const location = `${JSON.stringify(relativePath)}${finding.line ? `:${finding.line}` : ''}`;
  return `${location}: ${finding.kind}. Remove it from tracked files, rotate a real credential, and rerun node evals/check-repo-secrets.mjs.`;
}

function run() {
  const root = execFileSync('git', ['rev-parse', '--show-toplevel'], { encoding: 'utf8' }).trim();
  const tracked = execFileSync('git', ['ls-files', '-z', '--cached'], { cwd: root, maxBuffer: 32 * 1024 * 1024 });
  let failures = 0;
  for (const relativePath of tracked.toString('utf8').split('\0').filter(Boolean)) {
    try {
      const absolutePath = path.join(root, relativePath);
      const stat = lstatSync(absolutePath);
      // Never follow a tracked symlink to a file outside the repository.
      const content = stat.isSymbolicLink() ? Buffer.alloc(0) : readFileSync(absolutePath);
      for (const finding of scanCandidate(relativePath, content)) {
        console.error(formatFinding(relativePath, finding));
        failures++;
      }
    } catch (error) {
      console.error(`${JSON.stringify(relativePath)}: cannot inspect tracked file (${error.code ?? 'unknown error'}). Stage its deletion or restore it, then rerun the gate.`);
      failures++;
    }
  }
  if (failures) {
    console.error(`Credential gate failed: ${failures} finding(s). Values are intentionally omitted.`);
    process.exitCode = 1;
  } else {
    console.log('Credential gate passed for tracked files. This is a scoped check, not a full secret audit.');
  }
}

if (process.argv[1] && import.meta.url === pathToFileURL(path.resolve(process.argv[1])).href) run();
