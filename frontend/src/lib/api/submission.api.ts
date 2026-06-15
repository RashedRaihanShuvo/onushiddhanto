import { apiClient } from './axios';

export interface SubmissionRequest {
  problemId: string;
  submittedAnswer: string;
  timeTakenSeconds?: number;
}

export interface RatingUpdate {
  category: string;
  oldRating: number;
  newRating: number;
  ratingDelta: number;
}

export interface SubmissionResult {
  submissionId: string;
  problemId: string;
  problemTitle: string;
  contestId?: string;
  verdict: 'CORRECT' | 'WRONG';
  submittedAnswer: string;
  correctAnswer: string;
  explanationBangla?: string;
  timeTakenSeconds: number;
  isPractice: boolean;
  ratingUpdate?: RatingUpdate;
  submittedAt: string;
}

export const submissionApi = {
  submitPractice: (data: SubmissionRequest) =>
    apiClient.post<SubmissionResult>('/submissions/practice', {
      problemId: data.problemId,
      submittedAnswer: data.submittedAnswer,
      timeTakenSeconds: data.timeTakenSeconds ?? 0,
    }).then((r) => r.data),

  submitContest: (contestId: string, data: SubmissionRequest) =>
    apiClient.post<SubmissionResult>(`/submissions/contest/${contestId}`, {
      problemId: data.problemId,
      submittedAnswer: data.submittedAnswer,
      timeTakenSeconds: data.timeTakenSeconds ?? 0,
    }).then((r) => r.data),

  getMySubmissions: (page = 0) =>
    apiClient.get(`/submissions/my?page=${page}`).then((r) => r.data),

  getMyStats: () =>
    apiClient.get('/submissions/my/stats').then((r) => r.data),

  getProblemSubmissions: (problemId: string) =>
    apiClient.get(`/submissions/problem/${problemId}`).then((r) => r.data),
};
