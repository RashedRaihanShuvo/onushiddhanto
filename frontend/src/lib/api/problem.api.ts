import { apiClient } from './axios';
import type { Problem, ProblemSummary, ProblemFilter, ProblemListResponse } from '@/lib/types/problem.types';

export const problemApi = {
  getAll: (filter: ProblemFilter = {}) => {
    const params = new URLSearchParams();
    Object.entries(filter).forEach(([k, v]) => {
      if (v !== undefined && v !== '') params.set(k, String(v));
    });
    return apiClient.get<ProblemListResponse>(`/problems?${params}`).then((r) => r.data);
  },

  getById: (id: string) =>
    apiClient.get<Problem>(`/problems/${id}`).then((r) => r.data),

  getRecommended: () =>
    apiClient.get<ProblemSummary[]>('/problems/recommended').then((r) => r.data),
};
