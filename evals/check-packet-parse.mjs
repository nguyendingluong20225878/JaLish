// Checks that the trial import script reads the N5 Self-introduction packet the same way as
// SelfIntroductionPacketPostgresTest: same pair fields, three options in packet order with B correct,
// the same explanation and sourceVersion. Runs `import-packet-trial.ps1 -ParseOnly` only: no API call,
// no Docker, no secrets. The emails are required script parameters and are never used with -ParseOnly.
import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
import assert from 'node:assert/strict';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const workstream = join(root, 'workstreams', '011-e3-self-introduction');
const script = join(workstream, 'trial', 'import-packet-trial.ps1');
const packetPath = join(workstream, 'self-introduction-n5-r1-packet.md');

// ---- Independent parse, mirroring SelfIntroductionPacketPostgresTest.Packet ----
const lines = readFileSync(packetPath, 'utf8').replace(/^﻿/, '').split(/\r?\n/);
function section(number) {
  let start = -1, end = lines.length;
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].startsWith(`## ${number} `)) start = i;
    else if (start >= 0 && lines[i].startsWith('## ')) { end = i; break; }
  }
  assert.ok(start >= 0, `Missing packet section ${number}`);
  return lines.slice(start, end);
}
function cells(sec, key) {
  const rows = sec.filter(line => line.startsWith(`| ${key} |`));
  assert.equal(rows.length, 1, `Expected one packet row for ${key}`);
  return rows[0].slice(2, -2).split(' | ');
}
const row = (sec, key) => cells(sec, key).at(-1);
const code = cell => cell.startsWith('`') ? cell.slice(1, cell.indexOf('`', 1)) : cell;
function quote(sec, prefix) {
  const rows = sec.filter(line => line.startsWith(`> ${prefix}`));
  assert.equal(rows.length, 1, `Expected one packet quote starting ${prefix}`);
  return rows[0].slice(2);
}

const learner = section('1.'), pairSec = section('3.'), prov = section('4.');
const author = code(row(pairSec, '`sourceAuthor`'));
const titleCells = cells(prov, '`title`');
const attribution = code(titleCells[4]), license = code(titleCells[5]);
const rightsBasis = quote(prov, `Content owner ${author} confirmed`);
const expectedPair = {
  englishLemma: code(row(pairSec, '`englishLemma`')),
  japaneseLemma: code(row(pairSec, '`japaneseLemma`')),
  partOfSpeech: code(row(pairSec, '`partOfSpeech`')),
  englishDefinition: row(pairSec, '`englishDefinition`'),
  japaneseSenseDefinition: row(pairSec, '`japaneseSenseDefinition`'),
  displayEnglish: row(pairSec, '`displayEnglish`'),
  displayJapanese: row(pairSec, '`displayJapanese`'),
  japaneseReading: row(pairSec, '`japaneseReading`'),
  usageNoteEnglish: row(pairSec, '`usageNoteEnglish`'),
  contextEnglish: row(pairSec, '`contextEnglish`'),
  contextJapanese: row(pairSec, '`contextJapanese`'),
  exampleEnglish: row(pairSec, '`exampleEnglish`'),
  exampleJapanese: row(pairSec, '`exampleJapanese`'),
  sourceKind: code(row(pairSec, '`sourceKind`')),
  sourceUrl: null,
  sourceAuthor: author,
  sourceVersion: code(row(pairSec, '`sourceVersion`')),
  licenseCode: license,
};
const optionText = [row(learner, 'option thứ tự 0 (A)'), row(learner, 'option thứ tự 1 (B, đúng)'),
  row(learner, 'option thứ tự 2 (C)')];
const explanation = quote(learner, `“${optionText[1]}”`);
const optionRows = prov.filter(line => line.startsWith('| `option:` '));
assert.equal(optionRows.length, 3, 'Expected three option provenance rows');

// Same invariants the PostgreSQL dry run asserts.
assert.equal(author, 'nguyendingluong20225878');
assert.equal(attribution, 'JaLish');
assert.equal(license, 'JALISH-ORIGINAL');
assert.equal(code(row(pairSec, '`licenseCode`')), license);
assert.ok(expectedPair.sourceVersion.startsWith('packet-blob:'), 'sourceVersion must pin a packet blob');
assert.equal(expectedPair.englishLemma, "I'm [name]");
assert.equal(expectedPair.partOfSpeech, 'expression');
assert.equal(expectedPair.sourceKind, 'original');

// ---- The script's own parse ----
const command = "[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false); " +
  `& '${script.replaceAll("'", "''")}' -ParseOnly -EditorEmail parse-only@example.invalid ` +
  '-PublisherEmail parse-only@example.invalid';
const output = execFileSync('pwsh', ['-NoProfile', '-NonInteractive', '-Command', command],
  { encoding: 'utf8', stdio: ['ignore', 'pipe', 'inherit'] });
const parsed = JSON.parse(output.replace(/^﻿/, ''));

assert.deepEqual(parsed.pair, expectedPair, 'Pair fields differ between the script and the packet test parser');
assert.equal(parsed.explanation, explanation, 'Explanation differs');
assert.equal(parsed.options.length, 3, 'Expected three options');
parsed.options.forEach((option, i) => {
  assert.equal(option.correct, i === 1, `Option ${i} correctness`);
  assert.deepEqual(option.content, {
    text: optionText[i], authorName: author, sourceKind: 'original',
    referenceNote: optionRows[i].slice(2).split(' | ')[2], rightsBasis, licenseCode: license, attribution,
  }, `Option ${i} content or provenance differs`);
});
console.log(`Packet parse check passed: pair (${Object.keys(expectedPair).length} fields), 3 options, ` +
  `explanation and ${expectedPair.sourceVersion} match the PostgreSQL dry-run parser.`);
