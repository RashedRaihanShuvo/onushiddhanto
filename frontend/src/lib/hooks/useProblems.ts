'use client';

import { useQuery } from '@tanstack/react-query';
import { problemApi } from '@/lib/api/problem.api';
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
