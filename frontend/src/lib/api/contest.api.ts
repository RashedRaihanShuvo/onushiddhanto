import { apiClient } from './axios';
import type { Contest, ContestListResponse, LeaderboardEntry } from '@/lib/types/contest.types';

export const contestApi = {
  getAll: (page = 0, size = 10) =>
    apiClient.get<ContestListResponse>(`/contests?page=${page}&size=${size}`).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Contest>(`/contests/${id}`).then((r) => r.data),

  register: (id: number) =>
    apiClient.post(`/contests/${id}/register`).then((r) => r.data),

  getLeaderboard: (id: number) =>
    apiClient.get<LeaderboardEntry[]>(`/contests/${id}/leaderboard`).then((r) => r.data),
};
