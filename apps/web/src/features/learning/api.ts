import { authApi } from '../auth/api';

export type SelfIntroductionUnit = {
  unitId: string;
  unitRevisionId: string;
  titleEn: string;
  objectiveEn: string;
  activity: {
    activityId: string;
    activityRevisionId: string;
    type: 'single_choice';
    schemaVersion: 1;
    prompt: string;
    options: { id: string; text: string }[];
    pairRevisionId: string;
    attribution: { componentKey: string; text: string }[];
  };
  // No attempt/progress row exists yet; version 0 is the future POST baseVersion.
  progress: { state: 'not_started'; version: 0; persisted: false };
};

export const learningUnitApi = {
  selfIntroduction: () => authApi.authenticated<SelfIntroductionUnit>('/learning/units/self-introduction'),
};
