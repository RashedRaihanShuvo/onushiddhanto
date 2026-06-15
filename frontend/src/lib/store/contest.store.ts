import { create } from 'zustand';
import type { Contest } from '@/lib/types/contest.types';

interface ContestState {
  activeContest: Contest | null;
  solvedProblems: number[];
  selectedProblemId: number | null;
  setActiveContest: (contest: Contest | null) => void;
  markSolved: (id: number) => void;
  selectProblem: (id: number | null) => void;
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
