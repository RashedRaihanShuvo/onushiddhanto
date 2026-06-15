export type ProblemCategory =
  | 'MATHEMATICAL_LOGIC'
  | 'GEOMETRIC_ANALYSIS'
  | 'ALGORITHMIC_THINKING'
  | 'DATA_INTERPRETATION'
  | 'MENTAL_ABILITY';

export type ProblemType = 'MCQ' | 'SHORT_ANSWER';
export type Difficulty = 'BEGINNER' | 'EASY' | 'MEDIUM' | 'HARD' | 'EXPERT';
export type ProblemStatus = 'DRAFT' | 'PUBLISHED';

export const DIFFICULTY_LABELS: Record<Difficulty, string> = {
  BEGINNER: 'শিক্ষার্থী',
  EASY: 'সহজ',
  MEDIUM: 'মধ্যম',
  HARD: 'কঠিন',
  EXPERT: 'অতি কঠিন',
};

export const CATEGORY_LABELS: Record<ProblemCategory, string> = {
  MATHEMATICAL_LOGIC: 'গাণিতিক যুক্তি',
  GEOMETRIC_ANALYSIS: 'জ্যামিতিক বিশ্লেষণ',
  ALGORITHMIC_THINKING: 'অ্যালগরিদমিক চিন্তা',
  DATA_INTERPRETATION: 'উপাত্ত বিশ্লেষণ',
  MENTAL_ABILITY: 'মানসিক দক্ষতা',
};

export const CATEGORY_COLORS: Record<ProblemCategory, { bg: string; text: string }> = {
  MATHEMATICAL_LOGIC: { bg: 'bg-blue-100', text: 'text-blue-700' },
  GEOMETRIC_ANALYSIS: { bg: 'bg-purple-100', text: 'text-purple-700' },
  ALGORITHMIC_THINKING: { bg: 'bg-cyan-100', text: 'text-cyan-700' },
  DATA_INTERPRETATION: { bg: 'bg-orange-100', text: 'text-orange-700' },
  MENTAL_ABILITY: { bg: 'bg-pink-100', text: 'text-pink-700' },
};

// Matches backend ProblemOptionResponse
export interface ProblemOption {
  optionKey: string;      // "A" | "B" | "C" | "D"
  optionTextBangla: string;
}

// Matches backend ProblemResponse (student view from GET /api/problems/{id})
export interface Problem {
  id: string;             // UUID
  titleBangla: string;
  questionBangla: string;
  explanationBangla?: string;
  category: ProblemCategory;
  difficulty: Difficulty;
  problemType: ProblemType;
  difficultyRating: number;
  options?: ProblemOption[];
  solved: boolean;
  createdAt: string;
}

// Matches backend ProblemSummaryResponse (list view)
export interface ProblemSummary {
  id: string;             // UUID
  titleBangla: string;
  category: ProblemCategory;
  difficulty: Difficulty;
  problemType: ProblemType;
  difficultyRating: number;
  status: ProblemStatus;
  solved: boolean;
}

export interface ProblemListResponse {
  content: ProblemSummary[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface ProblemFilter {
  category?: string;
  difficulty?: string;
  type?: ProblemType;
  search?: string;
  status?: ProblemStatus;
  page?: number;
  size?: number;
}
