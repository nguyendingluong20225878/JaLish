import { Fragment } from 'react';

// Kana, CJK ideographs, Japanese punctuation and full-width forms. Runs of these are Japanese inside
// English copy (for example an explanation that quotes the options), so screen readers need lang="ja".
const JAPANESE_RUN = /[　-〿぀-ヿㇰ-ㇿ㐀-䶿一-鿿＀-￯]+/g;

export type TextRun = { text: string; ja: boolean };

export function splitJapaneseRuns(text: string): TextRun[] {
  const runs: TextRun[] = [];
  let last = 0;
  for (const match of text.matchAll(JAPANESE_RUN)) {
    const start = match.index ?? 0;
    if (start > last) runs.push({ text: text.slice(last, start), ja: false });
    runs.push({ text: match[0], ja: true });
    last = start + match[0].length;
  }
  if (last < text.length) runs.push({ text: text.slice(last), ja: false });
  return runs;
}

/** English copy that may quote Japanese: each Japanese run gets its own lang="ja" span. */
export function MixedLanguageText({ text }: { text: string }) {
  return <>{splitJapaneseRuns(text).map((run, index) => run.ja
    ? <span lang="ja" key={index}>{run.text}</span>
    : <Fragment key={index}>{run.text}</Fragment>)}</>;
}
