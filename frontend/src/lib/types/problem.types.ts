export type ProblemType = 'MCQ' | 'SHORT_ANSWER';
export type DifficultyLabel = 'সহজ' | 'মধ্যম' | 'কঠিন' | 'অতি কঠিন';
export type ProblemStatus = 'DRAFT' | 'PUBLISHED';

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
  page?: number;
  size?: number;
}
