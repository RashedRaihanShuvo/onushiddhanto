export type ContestStatus = 'DRAFT' | 'SCHEDULED' | 'LIVE' | 'ENDED' | 'RATED';

// Matches ContestDetailResponse.ContestProblemInfo
export interface ContestProblemInfo {
  problemId: string;
  titleBangla: string;
  category: string;
  difficulty: string;
  problemOrder: number;
  pointValue: number;
  difficultyRating: number;
}

// Matches ContestResponse (list item)
export interface ContestSummary {
  id: string;
  title: string;
  descriptionBangla?: string;
  startTime: string;
  endTime: string;
  durationMinutes: number;
  status: ContestStatus;
  totalProblems: number;
  totalRegistered: number;
  createdAt: string;
}

// Matches ContestDetailResponse (single contest)
export interface ContestDetail {
  id: string;
  title: string;
  descriptionBangla?: string;
  startTime: string;
  endTime: string;
  durationMinutes: number;
  status: ContestStatus;
  totalRegistered: number;
  isRegistered: boolean;
  problems?: ContestProblemInfo[];
  createdAt: string;
}

// Matches LeaderboardResponse.LeaderboardEntry
export interface LeaderboardEntry {
  rank: number;
  studentId: string;
  studentName: string;
  totalScore: number;
  solveCount: number;
  lastSolveTime?: string;
}

// Matches LeaderboardResponse wrapper
export interface LeaderboardResponse {
  contestId: string;
  contestTitle: string;
  contestStatus: ContestStatus;
  totalParticipants: number;
  generatedAt: string;
  entries: LeaderboardEntry[];
}

export interface ContestListResponse {
  content: ContestSummary[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
