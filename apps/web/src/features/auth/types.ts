export type Access = { accessToken: string; expiresIn: number };
export type Profile = {
  id: string; email: string; knownLanguage: 'en' | 'ja' | null; targetLanguage: 'en' | 'ja' | null;
  englishLevel: 'A2' | 'B1' | 'B2' | 'C1' | null; japaneseLevel: 'N5' | 'N4' | 'N3' | 'N2' | 'N1' | null; timezone: string | null;
  dailyGoalMinutes: number | null; version: number;
};
export type ProfileUpdate = Omit<Profile, 'id' | 'email'> & {
  knownLanguage: 'en' | 'ja'; targetLanguage: 'en' | 'ja'; timezone: string; dailyGoalMinutes: number;
};
export type ApiError = { code: string; message: string; requestId: string };
