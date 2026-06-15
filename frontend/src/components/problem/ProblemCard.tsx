'use client';

import Link from 'next/link';
import { CheckCircle2 } from 'lucide-react';
import { cn } from '@/lib/utils';
import { toBengaliNumber } from '@/lib/utils/format';
import { CATEGORY_LABELS, CATEGORY_COLORS, DIFFICULTY_LABELS } from '@/lib/types/problem.types';
import type { ProblemSummary, ProblemCategory } from '@/lib/types/problem.types';

const DIFF_BADGE: Record<string, string> = {
  সহজ: 'bg-green-100 text-green-700',
  মধ্যম: 'bg-amber-100 text-amber-700',
  কঠিন: 'bg-red-100 text-red-700',
  'অতি কঠিন': 'bg-red-200 text-red-800',
  শিক্ষার্থী: 'bg-teal-100 text-teal-700',
};

interface Props {
  problem: ProblemSummary;
}

export function ProblemCard({ problem }: Props) {
  const diffLabel = DIFFICULTY_LABELS[problem.difficulty] ?? problem.difficulty;
  const diffStyle = DIFF_BADGE[diffLabel] ?? 'bg-gray-100 text-gray-600';

  const categoryKey = problem.category as ProblemCategory;
  const categoryLabel = CATEGORY_LABELS[categoryKey] ?? problem.category;
  const catColor = CATEGORY_COLORS[categoryKey] ?? { bg: 'bg-gray-100', text: 'text-gray-600' };

  return (
    <Link
      href={`/problems/${problem.id}`}
      className="group block rounded-xl border border-gray-100 bg-white p-4 shadow-sm hover:border-primary-300 hover:shadow-md transition-all"
    >
      {/* Title row */}
      <div className="flex items-start gap-2 mb-3">
        <h3 className="flex-1 text-sm font-semibold text-gray-900 group-hover:text-primary-700 font-bengali leading-snug line-clamp-2 transition-colors">
          {problem.titleBangla}
        </h3>
        {problem.solved && (
          <CheckCircle2 className="h-4 w-4 flex-shrink-0 text-green-500 mt-0.5" />
        )}
      </div>

      {/* Badges */}
      <div className="flex flex-wrap gap-1.5 mb-3">
        <span
          className={cn(
            'rounded-full px-2.5 py-0.5 text-xs font-medium font-bengali',
            catColor.bg,
            catColor.text,
          )}
        >
          {categoryLabel}
        </span>
        <span className={cn('rounded-full px-2.5 py-0.5 text-xs font-semibold font-bengali', diffStyle)}>
          {diffLabel}
        </span>
      </div>

      {/* Footer */}
      <div className="flex items-center justify-between text-xs text-gray-400 font-bengali">
        <span>রেটিং {toBengaliNumber(problem.difficultyRating)}</span>
        <span>{problem.problemType === 'MCQ' ? 'বহুনির্বাচনী' : 'সংক্ষিপ্ত উত্তর'}</span>
      </div>
    </Link>
  );
}
