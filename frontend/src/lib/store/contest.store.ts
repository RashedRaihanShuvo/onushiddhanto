import { create } from 'zustand';
import type { ContestDetail } from '@/lib/types/contest.types';

interface ContestState {
  activeContest: ContestDetail | null;
  solvedProblems: string[];
  selectedProblemId: string | null;
  setActiveContest: (contest: ContestDetail | null) => void;
  markSolved: (id: string) => void;
  selectProblem: (id: string | null) => void;
  reset: () => void;
}

export const useContestStore = create<ContestState>((set) => ({
  activeContest: null,
  solvedProblems: [],
  selectedProblemId: null,

  setActiveContest: (contest) =>
    set({ activeContest: contest, solvedProblems: [], selectedProblemId: null }),

  markSolved: (id) =>
    set((s) => ({
      solvedProblems: s.solvedProblems.includes(id)
        ? s.solvedProblems
        : [...s.solvedProblems, id],
    })),

  selectProblem: (id) => set({ selectedProblemId: id }),

  reset: () => set({ activeContest: null, solvedProblems: [], selectedProblemId: null }),
}));
