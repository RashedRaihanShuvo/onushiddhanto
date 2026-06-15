import { apiClient } from './axios';
import type {
  ContestSummary,
  ContestDetail,
  ContestListResponse,
  ContestProblemInfo,
  LeaderboardResponse,
} from '@/lib/types/contest.types';

export const contestApi = {
  getAll: (page = 0, size = 20, status?: string) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (status) params.set('status', status);
    return apiClient.get<ContestListResponse>(`/contests?${params}`).then((r) => r.data);
  },

  getById: (id: string) =>
    apiClient.get<ContestDetail>(`/contests/${id}`).then((r) => r.data),

  getProblems: (id: string) =>
    apiClient.get<ContestProblemInfo[]>(`/contests/${id}/problems`).then((r) => r.data),

  register: (id: string) =>
    apiClient.post(`/contests/${id}/register`).then((r) => r.data),

  getLeaderboard: (id: string) =>
    apiClient.get<LeaderboardResponse>(`/contests/${id}/leaderboard`).then((r) => r.data),

  getUpcoming: () =>
    apiClient.get<ContestSummary[]>('/contests/upcoming').then((r) => r.data),
};
