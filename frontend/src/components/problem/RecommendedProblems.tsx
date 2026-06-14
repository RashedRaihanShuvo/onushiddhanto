'use client';

import Link from 'next/link';
import { ChevronRight } from 'lucide-react';
import { useRecommendedProblems } from '@/lib/hooks/useProblems';
import { ProblemCard } from './ProblemCard';

function SkeletonCard() {
  return (
    <div className="w-64 flex-shrink-0 rounded-xl border border-gray-100 bg-white p-4 shadow-sm animate-pulse">
      <div className="h-4 bg-gray-200 rounded w-3/4 mb-3" />
      <div className="flex gap-2 mb-3">
        <div className="h-4 bg-gray-200 rounded-full w-20" />
        <div className="h-4 bg-gray-200 rounded-full w-14" />
      </div>
      <div className="flex justify-between">
        <div className="h-3 bg-gray-200 rounded w-16" />
        <div className="h-3 bg-gray-200 rounded w-14" />
      </div>
    </div>
  );
}

export function RecommendedProblems() {
  const { data: problems, isLoading } = useRecommendedProblems();

  if (!isLoading && !problems?.length) return null;

  return (
    <section>
      <div className="flex items-center justify-between mb-3">
        <h2 className="text-lg font-bold text-gray-900 font-bengali">তোমার জন্য সুপারিশকৃত</h2>
        <Link
          href="/problems"
          className="flex items-center gap-0.5 text-sm text-primary-700 hover:underline font-bengali"
        >
          সব দেখো <ChevronRight className="h-4 w-4" />
        </Link>
      </div>

      <div className="flex gap-4 overflow-x-auto pb-2 snap-x snap-mandatory">
        {isLoading
          ? Array.from({ length: 5 }).map((_, i) => <SkeletonCard key={i} />)
          : problems!.slice(0, 5).map((problem) => (
              <div key={problem.id} className="w-64 flex-shrink-0 snap-start">
                <ProblemCard problem={problem} />
              </div>
            ))}
      </div>
    </section>
  );
}
