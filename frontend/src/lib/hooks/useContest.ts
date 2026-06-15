'use client';

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { contestApi } from '@/lib/api/contest.api';
import { submissionApi } from '@/lib/api/submission.api';
import type { SubmissionRequest } from '@/lib/api/submission.api';

export function useContestList(status?: string) {
  return useQuery({
    queryKey: ['contests', 'list', status],
    queryFn: () => contestApi.getAll(0, 20, status),
    staleTime: 1000 * 60 * 2,
  });
}

export function useContests(page = 0) {
  return useQuery({
    queryKey: ['contests', page],
    queryFn: () => contestApi.getAll(page),
    staleTime: 1000 * 60 * 2,
  });
}

export function useContest(id: string) {
  return useQuery({
    queryKey: ['contest', id],
    queryFn: () => contestApi.getById(id),
    enabled: !!id,
  });
}

export function useContestProblems(id: string, enabled = true) {
  return useQuery({
    queryKey: ['contest-problems', id],
    queryFn: () => contestApi.getProblems(id),
    enabled: !!id && enabled,
    staleTime: 1000 * 60 * 5,
  });
}

export function useContestLeaderboard(id: string, enabled = true) {
  return useQuery({
    queryKey: ['contest-leaderboard', id],
    queryFn: () => contestApi.getLeaderboard(id),
    enabled: !!id && enabled,
    refetchInterval: 30000,
  });
}

export function useRegisterContest() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => contestApi.register(id),
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: ['contest', id] });
    },
  });
}

export function useContestSubmit(contestId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (data: SubmissionRequest) => submissionApi.submitContest(contestId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['contest-leaderboard', contestId] });
    },
  });
}
