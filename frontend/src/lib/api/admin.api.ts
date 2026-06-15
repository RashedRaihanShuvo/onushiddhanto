import { apiClient } from './axios';
import type { Problem, ProblemSummary, ProblemListResponse } from '@/lib/types/problem.types';
import type { ContestSummary, ContestDetail, ContestListResponse } from '@/lib/types/contest.types';

// ─── Problem Admin Types ────────────────────────────────────────────────────

export interface AdminProblemFilter {
  publicationStatus?: 'DRAFT' | 'PUBLISHED' | '';
  category?: string;
  difficulty?: string;
  search?: string;
  page?: number;
  size?: number;
}

export interface OptionPayload {
  optionKey: string;       // "A" | "B" | "C" | "D"
  optionTextBangla: string;
}

export interface CreateProblemPayload {
  titleBangla: string;
  questionBangla: string;
  explanationBangla?: string;
  category: string;
  difficulty: string;      // Difficulty enum: BEGINNER | EASY | MEDIUM | HARD | EXPERT
  problemType: 'MCQ' | 'SHORT_ANSWER';
  difficultyRating: number;
  correctAnswer: string;   // For MCQ: "A"/"B"/"C"/"D". For SHORT_ANSWER: the answer text.
  options?: OptionPayload[];
}

// ─── Contest Admin Types ────────────────────────────────────────────────────

export interface CreateContestPayload {
  title: string;
  descriptionBangla?: string;
  startTime: string;   // ISO instant
  endTime: string;     // ISO instant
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

  getById: (id: string) =>
    apiClient.get<Problem>(`/problems/${id}`).then((r) => r.data),

  create: (data: CreateProblemPayload) =>
    apiClient.post<Problem>('/problems', data).then((r) => r.data),

  update: (id: string, data: Partial<CreateProblemPayload>) =>
    apiClient.put<Problem>(`/problems/${id}`, data).then((r) => r.data),

  delete: (id: string) =>
    apiClient.delete(`/problems/${id}`).then((r) => r.data),

  publish: (id: string) =>
    apiClient.post<ProblemSummary>(`/problems/${id}/publish`).then((r) => r.data),

  getPublished: (search?: string) => {
    const params = new URLSearchParams({ status: 'PUBLISHED', size: '50' });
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

  getById: (id: string) =>
    apiClient.get<ContestDetail>(`/contests/${id}`).then((r) => r.data),

  create: (data: CreateContestPayload) =>
    apiClient.post<ContestSummary>('/contests', data).then((r) => r.data),

  update: (id: string, data: Partial<CreateContestPayload>) =>
    apiClient.put<ContestSummary>(`/contests/${id}`, data).then((r) => r.data),

  addProblem: (contestId: string, problemId: string) =>
    apiClient
      .post(`/contests/${contestId}/problems`, { problemId })
      .then((r) => r.data),

  removeProblem: (contestId: string, problemId: string) =>
    apiClient
      .delete(`/contests/${contestId}/problems/${problemId}`)
      .then((r) => r.data),

  schedule: (contestId: string) =>
    apiClient.post<ContestSummary>(`/contests/${contestId}/schedule`).then((r) => r.data),

  cancel: (contestId: string) =>
    apiClient.post<ContestSummary>(`/contests/${contestId}/cancel`).then((r) => r.data),
};
