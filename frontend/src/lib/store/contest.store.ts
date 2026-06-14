import { create } from 'zustand';
import type { Contest, LeaderboardEntry } from '@/lib/types/contest.types';

interface ContestState {
  activeContest: Contest | null;
  leaderboard: LeaderboardEntry[];
  timeRemaining: number | null;
  setActiveContest: (contest: Contest | null) => void;
  setLeaderboard: (entries: LeaderboardEntry[]) => void;
  setTimeRemaining: (seconds: number | null) => void;
}

export const useContestStore = create<ContestState>((set) => ({
  activeContest: null,
  leaderboard: [],
  timeRemaining: null,

  setActiveContest: (contest) => set({ activeContest: contest }),
  setLeaderboard: (entries) => set({ leaderboard: entries }),
  setTimeRemaining: (seconds) => set({ timeRemaining: seconds }),
}));
