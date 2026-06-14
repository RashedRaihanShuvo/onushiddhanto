export type ProblemCategory =
  | 'MATHEMATICAL_LOGIC'
  | 'GEOMETRIC_ANALYSIS'
  | 'ALGORITHMIC_THINKING'
  | 'DATA_INTERPRETATION'
  | 'MENTAL_ABILITY';

export type ProblemType = 'MCQ' | 'SHORT_ANSWER';
export type DifficultyLabel = 'সহজ' | 'মধ্যম' | 'কঠিন' | 'অতি কঠিন';
export type ProblemStatus = 'DRAFT' | 'PUBLISHED';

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

export interface ProblemOption {
  id: number;
  text: string;
}

export interface Problem {
  id: number;
  title: string;
  statement: string;
  type: ProblemType;
  difficulty: number;
  difficultyLabel: DifficultyLabel;
  category: string;
  tags: string[];
  status: ProblemStatus;
  options?: ProblemOption[];
  solveCount: number;
  attemptCount: number;
  isSolved?: boolean;
}

export interface ProblemListResponse {
  content: Problem[];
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
  status?: 'SOLVED' | 'UNSOLVED';
  page?: number;
  size?: number;
}
