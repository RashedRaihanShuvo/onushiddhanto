'use client';

import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '@/lib/api/dashboard.api';

export function useDashboard() {
  return useQuery({
    queryKey: ['dashboard'],
    queryFn: () => dashboardApi.getDashboard(),
    staleTime: 1000 * 60 * 5,
  });
}

export function useRatingHistory() {
  return useQuery({
    queryKey: ['dashboard-improvement'],
    queryFn: () => dashboardApi.getImprovement(),
    staleTime: 1000 * 60 * 5,
  });
}

export function useWeakTopics() {
  return useQuery({
    queryKey: ['dashboard-weak-topics'],
    queryFn: () => dashboardApi.getWeakTopics(),
    staleTime: 1000 * 60 * 5,
  });
}

export function useLeaderboard(page = 0) {
  return useQuery({
    queryKey: ['leaderboard', page],
    queryFn: () => dashboardApi.getLeaderboard(page),
    staleTime: 1000 * 60 * 2,
  });
}

export function useMyRank() {
  return useQuery({
    queryKey: ['my-rank'],
    queryFn: () => dashboardApi.getMyRank(),
    staleTime: 1000 * 60 * 5,
  });
}
