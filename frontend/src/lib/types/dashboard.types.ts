export interface DashboardStats {
  totalSolved: number;
  totalAttempted: number;
  currentRating: number;
  currentStreak: number;
  longestStreak: number;
  rank: number;
  totalUsers: number;
}

export interface ActivityPoint {
  date: string;
  count: number;
}

export interface RatingPoint {
  date: string;
  rating: number;
  contestName?: string;
  contestTitle?: string;
  ratingChange?: number;
}

export interface WeakTopic {
  category: string;
  accuracy: number;
  attempted: number;
  solved: number;
  rating?: number;
}

export interface CategoryStat {
  category: string;
  solved: number;
  total: number;
  accuracy: number;
  rating?: number;
}

export interface CategoryRating {
  category: string;
  rating: number;
  fullMark: number;
}

export interface RecentSubmission {
  id: number;
  problemId: number;
  problemTitle: string;
  verdict: 'CORRECT' | 'WRONG' | 'PARTIAL';
  submittedAt: string;
  category: string;
}

export interface UpcomingContest {
  id: number;
  title: string;
  startTime: string;
  endTime: string;
  registrationCount: number;
  isRegistered?: boolean;
}

export interface ContestHistoryEntry {
  contestId: number;
  contestTitle: string;
  rank: number;
  ratingChange: number;
  newRating: number;
  participationDate: string;
}

export interface UserProfile {
  userId: number;
  username: string;
  name: string;
  email?: string;
  institution?: string;
  grade?: string;
  bio?: string;
  rating: number;
  maxRating?: number;
  totalSolved: number;
  longestStreak?: number;
  contestHistory?: ContestHistoryEntry[];
  categoryStats?: CategoryStat[];
}

export interface DashboardResponse {
  stats: DashboardStats;
  recentActivity: ActivityPoint[];
  ratingHistory: RatingPoint[];
  weakTopics: WeakTopic[];
  categoryStats: CategoryStat[];
  recentSubmissions?: RecentSubmission[];
  upcomingContests?: UpcomingContest[];
}

export interface GlobalLeaderboardEntry {
  rank: number;
  userId: number;
  username: string;
  name: string;
  rating: number;
  solvedCount: number;
  avatarUrl?: string;
}

export interface MyRankResponse {
  rank: number;
  rating: number;
  totalUsers: number;
}
