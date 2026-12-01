import type { AttemptResult, Card, Direction, Unit } from './types';

export const previewUnit: Unit = {
  id: '10000000-0000-4000-8000-000000000001',
  revisionId: '10000000-0000-4000-8000-000000000011',
  title: 'Self-introduction',
  objective: 'Introduce yourself with a name and a role using A は B です.',
  pairs: [
    { id: '20000000-0000-4000-8000-000000000001', revisionId: '20000000-0000-4000-8000-000000000011', senseEn: 'student (a person studying at a school)', displayJa: '学生', readingJa: 'がくせい', contextEn: 'I am a student.', contextJa: '私は学生です。' },
    { id: '20000000-0000-4000-8000-000000000002', revisionId: '20000000-0000-4000-8000-000000000012', senseEn: 'teacher (a person who teaches)', displayJa: '先生', readingJa: 'せんせい', contextEn: 'I am a teacher.', contextJa: '私は先生です。' },
  ],
  grammar: { pattern: 'A は B です', exampleEn: 'I am a student.', exampleJa: '私は学生です。', note: 'は marks the topic; です makes the statement polite.' },
  reading: { textEn: 'I am Ann. I am a student.', textJa: '私はアンです。学生です。' },
  listening: { transcriptEn: 'Nice to meet you. I am Ann. I am a student. Pleased to meet you.', transcriptJa: 'はじめまして。私はアンです。学生です。よろしくお願いします。', audioKind: 'browser-speech-mock' },
  question: { id: '30000000-0000-4000-8000-000000000001', prompt: 'Choose the Japanese sentence for “I am a student.”', options: [
    { id: '40000000-0000-4000-8000-000000000001', label: '私は学生です。' },
    { id: '40000000-0000-4000-8000-000000000002', label: '私は先生です。' },
    { id: '40000000-0000-4000-8000-000000000003', label: '学生は私です。' },
  ] },
};

export function previewAttempt(optionId: string): AttemptResult {
  return {
    correct: optionId === previewUnit.question.options[0].id,
    correctOptionId: previewUnit.question.options[0].id,
    explanation: '学生 means a student in this context. です makes the statement polite.',
    reviewReady: true,
  };
}

export function previewCards(direction: Direction): Card[] {
  return previewUnit.pairs.map(pair => ({
    pairId: pair.id, pairRevisionId: pair.revisionId,
    front: direction === 'en_to_ja' ? pair.senseEn : pair.displayJa,
    context: direction === 'en_to_ja' ? pair.contextEn : pair.contextJa,
    answer: direction === 'en_to_ja' ? pair.displayJa : pair.senseEn,
    reading: pair.readingJa, version: 0,
  }));
}
