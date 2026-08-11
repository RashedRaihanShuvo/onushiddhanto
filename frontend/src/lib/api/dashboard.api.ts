import { apiClient } from './axios';
import type {
  DashboardResponse,
  GlobalLeaderboardEntry,
  MyRankResponse,
} from '@/lib/types/dashboard.types';

export const dashboardApi = {
  getDashboard: () =>
    apiClient.get<DashboardResponse>('/dashboard').then((r) => r.data),

  getStats: () =>
    apiClient.get('/dashboard/stats').then((r) => r.data),

  getActivity: () =>
    apiClient.get('/dashboard/activity').then((r) => r.data),

  getImprovement: () =>
    apiClient.get('/dashboard/improvement').then((r) => r.data),

  getWeakTopics: () =>
    apiClient.get('/dashboard/weak-topics').then((r) => r.data),

  getLeaderboard: (page = 0) =>
    apiClient.get<{ content: GlobalLeaderboardEntry[] }>(`/leaderboard?page=${page}`)
      .then((r) => Array.isArray(r.data) ? r.data : (r.data?.content ?? [])),

  getCategoryLeaderboard: (category: string) =>
    apiClient.get<{ content: GlobalLeaderboardEntry[] }>(`/leaderboard/category/${category}`)
      .then((r) => Array.isArray(r.data) ? r.data : (r.data?.content ?? [])),

  getMyRank: () =>
    apiClient.get<MyRankResponse>('/leaderboard/my-rank').then((r) => r.data),
};
