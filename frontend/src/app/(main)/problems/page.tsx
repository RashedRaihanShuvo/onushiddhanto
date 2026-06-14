'use client';

import { useState } from 'react';
import { Search, ChevronLeft, ChevronRight } from 'lucide-react';
import { useProblems } from '@/lib/hooks/useProblems';
import { ProblemCard } from '@/components/problem/ProblemCard';
import { EmptyState } from '@/components/shared/EmptyState';
import { toBengaliNumber } from '@/lib/utils/format';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import type { ProblemFilter } from '@/lib/types/problem.types';

const CATEGORIES = [
  { key: '', label: 'সব' },
  ...Object.entries(CATEGORY_LABELS).map(([key, label]) => ({ key, label })),
];

const DIFFICULTIES = [
  { key: '', label: 'সব' },
  { key: 'EASY', label: 'সহজ' },
  { key: 'MEDIUM', label: 'মাঝারি' },
  { key: 'HARD', label: 'কঠিন' },
];

const STATUSES = [
  { key: '', label: 'সব' },
  { key: 'SOLVED', label: 'সমাধান করা' },
  { key: 'UNSOLVED', label: 'না করা' },
];

function ProblemCardSkeleton() {
  return (
    <div className="rounded-xl border border-gray-100 bg-white p-4 shadow-sm animate-pulse">
      <div className="flex items-start justify-between gap-2 mb-3">
        <div className="space-y-2 flex-1">
          <div className="h-4 bg-gray-200 rounded w-4/5" />
          <div className="h-4 bg-gray-200 rounded w-2/3" />
        </div>
        <div className="h-4 w-4 bg-gray-200 rounded-full flex-shrink-0" />
      </div>
      <div className="flex gap-1.5 mb-3">
        <div className="h-5 bg-gray-200 rounded-full w-24" />
        <div className="h-5 bg-gray-200 rounded-full w-16" />
      </div>
      <div className="flex justify-between">
        <div className="h-3 bg-gray-200 rounded w-20" />
        <div className="h-3 bg-gray-200 rounded w-16" />
      </div>
    </div>
  );
}

export default function ProblemsPage() {
  const [filter, setFilter] = useState<ProblemFilter>({ page: 0, size: 21 });

  const { data, isLoading } = useProblems(filter);

  const updateFilter = (partial: Partial<ProblemFilter>) => {
    const cleaned = Object.fromEntries(
      Object.entries(partial).map(([k, v]) => [k, v === '' ? undefined : v]),
    ) as Partial<ProblemFilter>;
    setFilter((f) => ({ ...f, ...cleaned, page: 0 }));
  };

  const currentPage = filter.page ?? 0;
  const totalPages = data?.totalPages ?? 1;

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Header */}
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">সমস্যার সংগ্রহ</h1>
        {data && (
          <p className="text-sm text-gray-500 font-bengali">
            মোট {toBengaliNumber(data.totalElements)} টি
          </p>
        )}
      </div>

      {/* Search */}
      <div className="relative">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
        <input
          type="text"
          placeholder="শিরোনাম বা বিষয় অনুযায়ী খুঁজুন..."
          className="w-full rounded-xl border border-gray-200 bg-white py-2.5 pl-10 pr-4 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 font-bengali"
          onChange={(e) => updateFilter({ search: e.target.value })}
        />
      </div>

      {/* Filters */}
      <div className="space-y-3">
        {/* Category */}
        <div className="flex gap-2 overflow-x-auto pb-1">
          {CATEGORIES.map(({ key, label }) => (
            <button
              key={key}
              onClick={() => updateFilter({ category: key as ProblemFilter['category'] })}
              className={`flex-shrink-0 rounded-full px-4 py-1.5 text-sm font-medium font-bengali transition-colors ${
                (filter.category ?? '') === key
                  ? 'bg-primary-700 text-white'
                  : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        {/* Difficulty + Status */}
        <div className="flex flex-wrap gap-x-6 gap-y-2">
          <div className="flex items-center gap-2">
            <span className="text-xs font-medium text-gray-400 font-bengali whitespace-nowrap">কঠিনত্ব:</span>
            <div className="flex gap-1.5">
              {DIFFICULTIES.map(({ key, label }) => (
                <button
                  key={key}
                  onClick={() => updateFilter({ difficulty: key as ProblemFilter['difficulty'] })}
                  className={`rounded-full px-3 py-1 text-xs font-semibold font-bengali transition-colors ${
                    (filter.difficulty ?? '') === key
                      ? 'bg-primary-700 text-white'
                      : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>

          <div className="flex items-center gap-2">
            <span className="text-xs font-medium text-gray-400 font-bengali whitespace-nowrap">অবস্থা:</span>
            <div className="flex gap-1.5">
              {STATUSES.map(({ key, label }) => (
                <button
                  key={key}
                  onClick={() => updateFilter({ status: key as ProblemFilter['status'] })}
                  className={`rounded-full px-3 py-1 text-xs font-semibold font-bengali transition-colors ${
                    (filter.status ?? '') === key
                      ? 'bg-primary-700 text-white'
                      : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
                  }`}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Grid */}
      {isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 9 }).map((_, i) => (
            <ProblemCardSkeleton key={i} />
          ))}
        </div>
      ) : !data?.content?.length ? (
        <EmptyState
          title="কোনো সমস্যা পাওয়া যায়নি"
          description="ভিন্ন ফিল্টার দিয়ে আবার চেষ্টা করুন।"
        />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {data.content.map((problem) => (
            <ProblemCard key={problem.id} problem={problem} />
          ))}
        </div>
      )}

      {/* Pagination */}
      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-center gap-4 pt-2">
          <button
            onClick={() => setFilter((f) => ({ ...f, page: Math.max(0, (f.page ?? 0) - 1) }))}
            disabled={currentPage === 0}
            className="flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-medium font-bengali text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          >
            <ChevronLeft className="h-4 w-4" /> আগে
          </button>
          <span className="text-sm text-gray-500 font-bengali">
            পাতা {toBengaliNumber(currentPage + 1)} / {toBengaliNumber(totalPages)}
          </span>
          <button
            onClick={() =>
              setFilter((f) => ({ ...f, page: Math.min(totalPages - 1, (f.page ?? 0) + 1) }))
            }
            disabled={currentPage >= totalPages - 1}
            className="flex items-center gap-1 rounded-lg px-3 py-2 text-sm font-medium font-bengali text-gray-600 hover:bg-gray-100 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          >
            পরে <ChevronRight className="h-4 w-4" />
          </button>
        </div>
      )}
    </div>
  );
}
