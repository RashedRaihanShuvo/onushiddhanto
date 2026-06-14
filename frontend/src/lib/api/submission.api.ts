import { apiClient } from './axios';

export interface SubmissionRequest {
  problemId: number;
  answer: string;
}

export interface SubmissionResult {
  id: number;
  verdict: 'CORRECT' | 'WRONG';
  explanation?: string;
  correctOptionId?: number;
  timeTaken?: number;
  ratingChange?: number;
}

export const submissionApi = {
  submitPractice: (data: SubmissionRequest) =>
    apiClient.post<SubmissionResult>('/submissions/practice', data).then((r) => r.data),

  submitContest: (contestId: number, data: SubmissionRequest) =>
    apiClient.post<SubmissionResult>(`/submissions/contest/${contestId}`, data).then((r) => r.data),

  getMySubmissions: (page = 0) =>
    apiClient.get(`/submissions/my?page=${page}`).then((r) => r.data),

  getMyStats: () =>
    apiClient.get('/submissions/my/stats').then((r) => r.data),

  getProblemSubmissions: (problemId: number) =>
    apiClient.get(`/submissions/problem/${problemId}`).then((r) => r.data),
};
