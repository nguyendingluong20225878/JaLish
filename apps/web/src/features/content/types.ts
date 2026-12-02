export type Draft = { pairId: string; revisionId: string; status: 'draft' | 'in_review' | 'approved' | 'published'; version: number };
export type Pair = {
  pairId: string; revisionId: string; displayEnglish: string; displayJapanese: string; japaneseReading: string;
  definitionEnglish: string; usageNoteEnglish: string; contextEnglish: string; contextJapanese: string;
  examples: { english: string; japanese: string; japaneseReading: string | null }[];
};
export type RevisionReview = { draft: Draft; pair: Pair; sourceKind: string; sourceUrl: string | null;
  sourceAuthor: string; sourceVersion: string | null; licenseCode: string; rightsConfirmed: boolean };
export type CreatePair = {
  englishLemma: string; japaneseLemma: string; partOfSpeech: string; englishDefinition: string;
  japaneseSenseDefinition: string; displayEnglish: string; displayJapanese: string; japaneseReading: string;
  usageNoteEnglish: string; contextEnglish: string; contextJapanese: string; exampleEnglish: string;
  exampleJapanese: string; sourceKind: 'original' | 'external'; sourceUrl: string | null;
  sourceAuthor: string; sourceVersion: string | null; licenseCode: string;
};
