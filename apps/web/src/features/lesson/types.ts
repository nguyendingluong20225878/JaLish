export type Direction = 'en_to_ja' | 'ja_to_en';
export type ApiErrorBody = { code: string; message: string; requestId: string };
export type Pair = {
  id: string; revisionId: string; senseEn: string; displayJa: string; readingJa: string;
  contextEn: string; contextJa: string;
};
export type Unit = {
  id: string; revisionId: string; title: string; objective: string;
  pairs: Pair[];
  grammar: { pattern: string; exampleEn: string; exampleJa: string; note: string };
  reading: { textEn: string; textJa: string };
  listening: { transcriptEn: string; transcriptJa: string; audioKind: string };
  question: { id: string; prompt: string; options: { id: string; label: string }[] };
};
export type Card = { pairId: string; pairRevisionId: string; front: string; context: string; answer: string; reading: string; version: number };
export type AttemptResult = { correct: boolean; correctOptionId: string; explanation: string; reviewReady: boolean };
