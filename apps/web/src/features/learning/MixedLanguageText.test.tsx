// Pure rendering tests for Japanese runs inside English copy; no API or backend involved.
import { afterEach, expect, test } from 'vitest';
import { cleanup, render } from '@testing-library/react';
import { MixedLanguageText, splitJapaneseRuns } from './MixedLanguageText';

afterEach(cleanup);

test('splits English copy into English and Japanese runs without losing characters', () => {
  const text = '“ミナです。” gives your own name politely. “こちらはミナさんです。” introduces Mina to someone else.';
  const runs = splitJapaneseRuns(text);
  expect(runs.map(run => run.text).join('')).toBe(text);
  expect(runs.filter(run => run.ja).map(run => run.text)).toEqual(['ミナです。', 'こちらはミナさんです。']);
});

test('plain English and plain Japanese stay a single run', () => {
  expect(splitJapaneseRuns('No Japanese here.')).toEqual([{ text: 'No Japanese here.', ja: false }]);
  expect(splitJapaneseRuns('私は学生です。')).toEqual([{ text: '私は学生です。', ja: true }]);
  expect(splitJapaneseRuns('')).toEqual([]);
  expect(splitJapaneseRuns('Name 𠮷田 here')).toEqual([
    { text: 'Name ', ja: false }, { text: '𠮷田', ja: true }, { text: ' here', ja: false }]);
});

test('each Japanese run is marked lang="ja" for screen readers', () => {
  const { container } = render(<p><MixedLanguageText text={'“ミナさんですか。” asks whether the other person is Mina.'} /></p>);
  const marked = [...container.querySelectorAll('[lang="ja"]')].map(node => node.textContent);
  expect(marked).toEqual(['ミナさんですか。']);
  expect(container.textContent).toBe('“ミナさんですか。” asks whether the other person is Mina.');
});
