'use client';

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  adminProblemApi,
  adminContestApi,
  type AdminProblemFilter,
  type CreateProblemPayload,
  type CreateContestPayload,
} from '@/lib/api/admin.api';

// ─── Problem Hooks ──────────────────────────────────────────────────────────

export function useAdminProblems(filter: AdminProblemFilter = {}) {
  return useQuery({
    queryKey: ['admin', 'problems', filter],
    queryFn: () => adminProblemApi.getAll(filter),
  });
}

export function useAdminProblem(id: string | null) {
  return useQuery({
    queryKey: ['admin', 'problem', id],
    queryFn: () => adminProblemApi.getById(id!),
    enabled: id !== null,
  });
}

export function usePublishedProblems(search: string) {
  return useQuery({
    queryKey: ['admin', 'published-problems', search],
    queryFn: () => adminProblemApi.getPublished(search),
    staleTime: 30_000,
  });
}

export function useCreateProblem() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: CreateProblemPayload) => adminProblemApi.create(data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'problems'] });
    },
  });
}

export function useUpdateProblem(id: string) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<CreateProblemPayload>) => adminProblemApi.update(id, data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'problems'] });
      qc.invalidateQueries({ queryKey: ['admin', 'problem', id] });
    },
  });
}

export function useDeleteProblem() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => adminProblemApi.delete(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'problems'] });
    },
  });
}

export function usePublishProblem() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => adminProblemApi.publish(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'problems'] });
    },
  });
}

// ─── Contest Hooks ──────────────────────────────────────────────────────────

export function useAdminContests(page = 0) {
  return useQuery({
    queryKey: ['admin', 'contests', page],
    queryFn: () => adminContestApi.getAll(page),
  });
}

export function useAdminContest(id: string | null) {
  return useQuery({
    queryKey: ['admin', 'contest', id],
    queryFn: () => adminContestApi.getById(id!),
    enabled: id !== null,
  });
}

export function useCreateContest() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: CreateContestPayload) => adminContestApi.create(data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'contests'] });
    },
  });
}

export function useUpdateContest(id: string) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: Partial<CreateContestPayload>) => adminContestApi.update(id, data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'contests'] });
      qc.invalidateQueries({ queryKey: ['admin', 'contest', id] });
    },
  });
}

export function useAddContestProblem(contestId: string) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (problemId: string) => adminContestApi.addProblem(contestId, problemId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'contest', contestId] });
    },
  });
}

export function useScheduleContest() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => adminContestApi.schedule(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'contests'] });
    },
  });
}

export function useCancelContest() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => adminContestApi.cancel(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin', 'contests'] });
    },
  });
}
