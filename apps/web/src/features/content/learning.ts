import { authApi } from '../auth/api';

// CMS contract for the draft E3 content slice. No learner attempt or progress API is exposed here.
export type AuthoredText = {
  text: string;
  authorName: string;
  sourceKind: 'original';
  referenceNote: string;
  rightsBasis: string;
  licenseCode: string;
  attribution: string;
};
export type LearningUnitCreate = {
  titleEn: AuthoredText;
  objectiveEn: AuthoredText;
  promptEn: AuthoredText;
  explanationEn: AuthoredText;
  pairRevisionId: string;
  options: { content: AuthoredText; correct: boolean }[];
};
export type LearningRevision = {
  unitId: string;
  unitRevisionId: string;
  activityRevisionId: string;
  status: 'draft' | 'in_review' | 'approved' | 'published';
  version: number;
};
export type LearningReview = {
  revision: LearningRevision;
  pairRevisionId: string;
  titleEn: string;
  objectiveEn: string;
  promptEn: string;
  explanationEn: string;
  options: { id: string; text: string; correct: boolean }[];
  provenance: { componentKey: string; authorName: string; sourceKind: 'original';
    referenceNote: string; rightsBasis: string; licenseCode: string; attribution: string }[];
  rightsConfirmed: boolean;
};
export const learningContentApi = {
  create: (input: LearningUnitCreate) => authApi.authenticated<LearningRevision>('/cms/units', 'POST', input),
  review: (id: string) => authApi.authenticated<LearningReview>(`/cms/units/revisions/${encodeURIComponent(id)}`),
  submit: (revision: LearningRevision) => authApi.authenticated<LearningRevision>(
    `/cms/units/revisions/${encodeURIComponent(revision.unitRevisionId)}/submit`, 'POST', { version: revision.version }),
  approve: (revision: LearningRevision, rightsConfirmed: boolean) => authApi.authenticated<LearningRevision>(
    `/cms/units/revisions/${encodeURIComponent(revision.unitRevisionId)}/approve`, 'POST',
    { version: revision.version, rightsConfirmed }),
  publish: (revision: LearningRevision) => authApi.authenticated<LearningRevision>(
    `/cms/units/revisions/${encodeURIComponent(revision.unitRevisionId)}/publish`, 'POST', { version: revision.version }),
};
