import { apiClient } from './axios';
import type { Contest, ContestListResponse, ContestProblemFull, LeaderboardEntry } from '@/lib/types/contest.types';

export const contestApi = {
  getAll: (page = 0, size = 20, status?: string) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (status) params.set('status', status);
    return apiClient.get<ContestListResponse>(`/contests?${params}`).then((r) => r.data);
  },

  getById: (id: number) =>
    apiClient.get<Contest>(`/contests/${id}`).then((r) => r.data),

  getProblems: (id: number) =>
    apiClient.get<ContestProblemFull[]>(`/contests/${id}/problems`).then((r) => r.data),

  register: (id: number) =>
    apiClient.post(`/contests/${id}/register`).then((r) => r.data),

  getLeaderboard: (id: number) =>
    apiClient.get<LeaderboardEntry[]>(`/contests/${id}/leaderboard`).then((r) => r.data),
};
