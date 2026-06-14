'use client';

import { useState } from 'react';
import { useProblems } from '@/lib/hooks/useProblems';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { EmptyState } from '@/components/shared/EmptyState';
import { getDifficultyInfo } from '@/lib/utils/rating';
import { toBengaliNumber } from '@/lib/utils/format';
import Link from 'next/link';
import { Search } from 'lucide-react';
import type { ProblemFilter } from '@/lib/types/problem.types';

const CATEGORIES = ['সব', 'গণিত', 'বিজ্ঞান', 'যুক্তি', 'ভাষা', 'সাধারণ জ্ঞান'];

export default function ProblemsPage() {
  const [filter, setFilter] = useState<ProblemFilter>({ page: 0, size: 20 });
  const { data, isLoading } = useProblems(filter);

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">সমস্যার সংগ্রহ</h1>
        {data && (
          <p className="text-sm text-gray-500 font-bengali">
            মোট {toBengaliNumber(data.totalElements)} টি সমস্যা
          </p>
        )}
      </div>

      {/* Search */}
      <div className="relative">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-gray-400" />
        <input
          type="text"
          placeholder="সমস্যা খুঁজুন..."
          className="w-full rounded-lg border border-gray-200 bg-white py-2.5 pl-10 pr-4 text-sm focus:border-primary-700 focus:outline-none focus:ring-2 focus:ring-primary-100 font-bengali"
          onChange={(e) => setFilter((f) => ({ ...f, search: e.target.value, page: 0 }))}
        />
      </div>

      {/* Category filter */}
      <div className="flex gap-2 flex-wrap">
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            onClick={() => setFilter((f) => ({ ...f, category: cat === 'সব' ? undefined : cat, page: 0 }))}
            className={`rounded-full px-4 py-1.5 text-sm font-medium font-bengali transition-colors
              ${(cat === 'সব' && !filter.category) || filter.category === cat
                ? 'bg-primary-700 text-white'
                : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
              }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* List */}
      {isLoading ? (
        <LoadingSpinner text="সমস্যা লোড হচ্ছে..." />
      ) : !data?.content?.length ? (
        <EmptyState title="কোনো সমস্যা পাওয়া যায়নি" description="ভিন্ন ফিল্টার চেষ্টা করুন।" />
      ) : (
        <div className="divide-y divide-gray-100 rounded-xl border border-gray-100 bg-white shadow-sm overflow-hidden">
          {data.content.map((problem) => {
            const diff = getDifficultyInfo(problem.difficulty);
            return (
              <Link
                key={problem.id}
                href={`/problems/${problem.id}`}
                className="flex items-center justify-between px-5 py-4 hover:bg-gray-50 transition-colors group"
              >
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-900 group-hover:text-primary-700 font-bengali truncate">
                    {problem.title}
                  </p>
                  <div className="mt-1 flex items-center gap-3 text-xs text-gray-400 font-bengali">
                    <span>{problem.category}</span>
                    <span>•</span>
                    <span>{problem.type === 'MCQ' ? 'বহুনির্বাচনী' : 'সংক্ষিপ্ত উত্তর'}</span>
                  </div>
                </div>
                <div className="ml-4 flex items-center gap-3 flex-shrink-0">
                  <span className={`text-xs font-semibold font-bengali ${diff.color}`}>
                    {diff.label}
                  </span>
                  <span className="text-xs text-gray-400 font-bengali">
                    {toBengaliNumber(problem.solveCount)} সমাধান
                  </span>
                </div>
              </Link>
            );
          })}
        </div>
      )}
    </div>
  );
}
