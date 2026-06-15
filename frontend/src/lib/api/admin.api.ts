import { apiClient } from './axios';
import type { Problem, ProblemListResponse } from '@/lib/types/problem.types';
import type { Contest, ContestListResponse, ContestProblem } from '@/lib/types/contest.types';

// ─── Problem Admin Types ────────────────────────────────────────────────────

export interface AdminProblemFilter {
  publicationStatus?: 'DRAFT' | 'PUBLISHED' | '';
  category?: string;
  difficulty?: string;
  search?: string;
  page?: number;
  size?: number;
}

export interface ProblemOptionPayload {
  text: string;
  isCorrect: boolean;
}

export interface CreateProblemPayload {
  title: string;
  statement: string;
  category: string;
  difficulty: number;
  difficultyLevel: string;
  type: 'MCQ' | 'SHORT_ANSWER';
  options?: ProblemOptionPayload[];
  explanation?: string;
}

// ─── Contest Admin Types ────────────────────────────────────────────────────

export interface CreateContestPayload {
  title: string;
  description: string;
  startTime: string;
  durationMinutes: number;
}

// ─── Admin Problem API ──────────────────────────────────────────────────────

export const adminProblemApi = {
  getAll: (filter: AdminProblemFilter = {}) => {
    const params = new URLSearchParams();
    Object.entries(filter).forEach(([k, v]) => {
      if (v !== undefined && v !== '') params.set(k, String(v));
    });
    return apiClient.get<ProblemListResponse>(`/problems?${params}`).then((r) => r.data);
  },

  getById: (id: number) =>
    apiClient.get<Problem>(`/problems/${id}`).then((r) => r.data),

  create: (data: CreateProblemPayload) =>
    apiClient.post<Problem>('/problems', data).then((r) => r.data),

  update: (id: number, data: Partial<CreateProblemPayload>) =>
    apiClient.put<Problem>(`/problems/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/problems/${id}`).then((r) => r.data),

  publish: (id: number) =>
    apiClient.post<Problem>(`/problems/${id}/publish`).then((r) => r.data),

  getPublished: (search?: string) => {
    const params = new URLSearchParams({ publicationStatus: 'PUBLISHED', size: '50' });
    if (search) params.set('search', search);
    return apiClient.get<ProblemListResponse>(`/problems?${params}`).then((r) => r.data);
  },
};

// ─── Admin Contest API ──────────────────────────────────────────────────────

export const adminContestApi = {
  getAll: (page = 0, size = 20) =>
    apiClient
      .get<ContestListResponse>(`/contests?page=${page}&size=${size}`)
      .then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Contest>(`/contests/${id}`).then((r) => r.data),

  create: (data: CreateContestPayload) =>
    apiClient.post<Contest>('/contests', data).then((r) => r.data),

  update: (id: number, data: Partial<CreateContestPayload>) =>
    apiClient.put<Contest>(`/contests/${id}`, data).then((r) => r.data),

  addProblem: (contestId: number, problemId: number) =>
    apiClient
      .post(`/contests/${contestId}/problems`, { problemId })
      .then((r) => r.data),

  removeProblem: (contestId: number, problemId: number) =>
    apiClient
      .delete(`/contests/${contestId}/problems/${problemId}`)
      .then((r) => r.data),

  schedule: (contestId: number) =>
    apiClient.post<Contest>(`/contests/${contestId}/schedule`).then((r) => r.data),

  cancel: (contestId: number) =>
    apiClient.post<Contest>(`/contests/${contestId}/cancel`).then((r) => r.data),
};
