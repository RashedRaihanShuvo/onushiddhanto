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
  contestTitle?: string;
}

export interface WeakTopic {
  category: string;
  accuracy: number;
  attempted: number;
  solved: number;
}

export interface CategoryStat {
  category: string;
  solved: number;
  total: number;
  accuracy: number;
}

export interface DashboardResponse {
  stats: DashboardStats;
  recentActivity: ActivityPoint[];
  ratingHistory: RatingPoint[];
  weakTopics: WeakTopic[];
  categoryStats: CategoryStat[];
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
