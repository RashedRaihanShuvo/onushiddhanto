'use client';

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { problemApi } from '@/lib/api/problem.api';
import { submissionApi, type SubmissionRequest } from '@/lib/api/submission.api';
import type { ProblemFilter } from '@/lib/types/problem.types';

export function useProblems(filter: ProblemFilter = {}) {
  return useQuery({
    queryKey: ['problems', filter],
    queryFn: () => problemApi.getAll(filter),
    staleTime: 1000 * 60 * 5,
  });
}

export function useProblem(id: number) {
  return useQuery({
    queryKey: ['problem', id],
    queryFn: () => problemApi.getById(id),
    enabled: !!id,
  });
}

export function useRecommendedProblems() {
  return useQuery({
    queryKey: ['problems', 'recommended'],
    queryFn: () => problemApi.getRecommended(),
    staleTime: 1000 * 60 * 10,
  });
}

export function usePracticeSubmit() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: SubmissionRequest) => submissionApi.submitPractice(data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['problems'] });
    },
  });
}
