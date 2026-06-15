'use client';

import { useState } from 'react';
import { Search, Plus, X, ChevronUp, ChevronDown } from 'lucide-react';
import { usePublishedProblems } from '@/lib/hooks/useAdmin';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import type { ContestProblem } from '@/lib/types/contest.types';

interface ContestProblemManagerProps {
  value: ContestProblem[];
  onChange: (problems: ContestProblem[]) => void;
}

const DIFFICULTY_BADGE: Record<string, string> = {
  সহজ: 'bg-green-100 text-green-700',
  মধ্যম: 'bg-amber-100 text-amber-700',
  কঠিন: 'bg-red-100 text-red-700',
  'অতি কঠিন': 'bg-purple-100 text-purple-700',
};

export function ContestProblemManager({ value: selected, onChange }: ContestProblemManagerProps) {
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');

  const { data: searchResult, isLoading } = usePublishedProblems(debouncedSearch);

  const handleSearchChange = (q: string) => {
    setSearch(q);
    // simple debounce via state update
    const t = setTimeout(() => setDebouncedSearch(q), 400);
    return () => clearTimeout(t);
  };

  const selectedIds = new Set(selected.map((p) => p.id));

  const addProblem = (problem: { id: number; title: string; difficulty: number; category: string }) => {
    if (selectedIds.has(problem.id)) return;
    onChange([...selected, { id: problem.id, title: problem.title, difficulty: problem.difficulty, category: problem.category }]);
  };

  const removeProblem = (id: number) => {
    onChange(selected.filter((p) => p.id !== id));
  };

  const moveUp = (index: number) => {
    if (index === 0) return;
    const updated = [...selected];
    [updated[index - 1], updated[index]] = [updated[index], updated[index - 1]];
    onChange(updated);
  };

  const moveDown = (index: number) => {
    if (index === selected.length - 1) return;
    const updated = [...selected];
    [updated[index], updated[index + 1]] = [updated[index + 1], updated[index]];
    onChange(updated);
  };

  const categoryLabel = (cat: string) =>
    CATEGORY_LABELS[cat as keyof typeof CATEGORY_LABELS] ?? cat;

  return (
    <div className="space-y-4">
      {/* Search published problems */}
      <div>
        <label className="block mb-1.5 text-sm font-medium text-gray-700 font-bengali">
          প্রকাশিত সমস্যা খুঁজুন
        </label>
        <div className="relative">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
          <input
            type="text"
            value={search}
            onChange={(e) => handleSearchChange(e.target.value)}
            placeholder="শিরোনাম অনুযায়ী খুঁজুন…"
            className="w-full rounded-lg border border-gray-300 bg-white py-2.5 pl-10 pr-4 text-sm outline-none focus:border-primary-700 focus:ring-2 focus:ring-primary-700/20 font-bengali"
          />
        </div>

        {/* Search results dropdown */}
        {(search || searchResult) && (
          <div className="mt-1 max-h-60 overflow-y-auto rounded-lg border border-gray-200 bg-white shadow-sm">
            {isLoading ? (
              <p className="p-3 text-sm text-gray-400 font-bengali">খোঁজা হচ্ছে…</p>
            ) : !searchResult?.content?.length ? (
              <p className="p-3 text-sm text-gray-400 font-bengali">কোনো সমস্যা পাওয়া যায়নি</p>
            ) : (
              searchResult.content.map((p) => {
                const isAdded = selectedIds.has(p.id);
                return (
                  <div
                    key={p.id}
                    className="flex items-center justify-between gap-3 px-3 py-2.5 border-b border-gray-50 last:border-0 hover:bg-gray-50"
                  >
                    <div className="min-w-0 flex-1">
                      <p className="truncate text-sm font-medium text-gray-800 font-bengali">{p.title}</p>
                      <p className="text-xs text-gray-400 font-bengali">{categoryLabel(p.category)}</p>
                    </div>
                    <button
                      type="button"
                      onClick={() => addProblem(p)}
                      disabled={isAdded}
                      className={`flex-shrink-0 flex items-center gap-1 rounded-lg px-2.5 py-1 text-xs font-semibold font-bengali transition-colors ${
                        isAdded
                          ? 'bg-gray-100 text-gray-400 cursor-not-allowed'
                          : 'bg-primary-700 text-white hover:bg-primary-800'
                      }`}
                    >
                      {isAdded ? (
                        'যোগ আছে'
                      ) : (
                        <><Plus className="h-3 w-3" /> যোগ করুন</>
                      )}
                    </button>
                  </div>
                );
              })
            )}
          </div>
        )}
      </div>

      {/* Selected problems list */}
      {selected.length > 0 ? (
        <div>
          <p className="mb-2 text-sm font-medium text-gray-700 font-bengali">
            নির্বাচিত সমস্যা ({selected.length} টি)
          </p>
          <div className="space-y-2">
            {selected.map((problem, index) => (
              <div
                key={problem.id}
                className="flex items-center gap-3 rounded-lg border border-gray-200 bg-white px-3 py-2.5"
              >
                {/* Order number */}
                <span className="w-6 flex-shrink-0 text-center text-xs font-bold text-gray-400">
                  {index + 1}
                </span>

                {/* Title + category */}
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm font-medium text-gray-800 font-bengali">{problem.title}</p>
                  <p className="text-xs text-gray-400 font-bengali">{categoryLabel(problem.category)}</p>
                </div>

                {/* Reorder arrows */}
                <div className="flex flex-col gap-0.5">
                  <button
                    type="button"
                    onClick={() => moveUp(index)}
                    disabled={index === 0}
                    className="rounded p-0.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                    aria-label="উপরে সরান"
                  >
                    <ChevronUp className="h-3.5 w-3.5" />
                  </button>
                  <button
                    type="button"
                    onClick={() => moveDown(index)}
                    disabled={index === selected.length - 1}
                    className="rounded p-0.5 text-gray-400 hover:bg-gray-100 hover:text-gray-600 disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                    aria-label="নিচে সরান"
                  >
                    <ChevronDown className="h-3.5 w-3.5" />
                  </button>
                </div>

                {/* Remove */}
                <button
                  type="button"
                  onClick={() => removeProblem(problem.id)}
                  className="flex-shrink-0 rounded-lg p-1 text-red-400 hover:bg-red-50 hover:text-red-600 transition-colors"
                  aria-label="সরিয়ে দিন"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="rounded-lg border border-dashed border-gray-200 bg-gray-50 py-8 text-center">
          <p className="text-sm text-gray-400 font-bengali">এখনো কোনো সমস্যা যোগ করা হয়নি</p>
          <p className="mt-1 text-xs text-gray-300 font-bengali">উপরে খোঁজ করে সমস্যা যোগ করুন</p>
        </div>
      )}
    </div>
  );
}
