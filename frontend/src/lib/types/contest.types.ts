export type ContestStatus = 'DRAFT' | 'SCHEDULED' | 'LIVE' | 'ENDED' | 'RATED';

export interface ContestProblem {
  id: number;
  title: string;
  difficulty: number;
  category: string;
}

export interface ContestProblemFull {
  id: number;
  title: string;
  statement: string;
  type: 'MCQ' | 'SHORT_ANSWER';
  difficulty: number;
  difficultyLabel: string;
  category: string;
  tags: string[];
  options?: { id: number; text: string }[];
  solveCount: number;
  attemptCount: number;
}

export interface Contest {
  id: number;
  title: string;
  description: string;
  startTime: string;
  endTime: string;
  status: ContestStatus;
  registrationCount: number;
  problems: ContestProblem[];
  isRegistered?: boolean;
}

export interface LeaderboardEntry {
  rank: number;
  userId: number;
  username: string;
  name: string;
  score: number;
  solvedCount: number;
  wrongAttempts: number;
  lastSubmissionTime: string;
}

export interface ContestListResponse {
  content: Contest[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
