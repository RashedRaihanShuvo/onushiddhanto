'use client';

import Link from 'next/link';
import { CheckCircle2, XCircle, MinusCircle } from 'lucide-react';
import type { RecentSubmission } from '@/lib/types/dashboard.types';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import { formatDateTime } from '@/lib/utils/format';

interface RecentSubmissionsProps {
  submissions: RecentSubmission[];
}

const VERDICT_CONFIG = {
  CORRECT: {
    label: 'সঠিক',
    Icon: CheckCircle2,
    color: 'text-green-600',
    bg: 'bg-green-50',
  },
  WRONG: {
    label: 'ভুল',
    Icon: XCircle,
    color: 'text-red-500',
    bg: 'bg-red-50',
  },
  PARTIAL: {
    label: 'আংশিক',
    Icon: MinusCircle,
    color: 'text-yellow-600',
    bg: 'bg-yellow-50',
  },
} as const;

export function RecentSubmissions({ submissions }: RecentSubmissionsProps) {
  if (!submissions || submissions.length === 0) {
    return (
      <div className="flex h-32 items-center justify-center rounded-lg bg-gray-50">
        <p className="text-sm text-gray-400 font-bengali">কোনো সাবমিশন নেই</p>
      </div>
    );
  }

  return (
    <div className="divide-y divide-gray-50">
      {submissions.slice(0, 10).map((sub) => {
        const cfg = VERDICT_CONFIG[sub.verdict] ?? VERDICT_CONFIG.WRONG;
        const { Icon } = cfg;
        const catLabel = CATEGORY_LABELS[sub.category as keyof typeof CATEGORY_LABELS] ?? sub.category;

        return (
          <div key={sub.id} className="flex items-center gap-3 py-2.5 first:pt-0 last:pb-0">
            <div className={`flex-shrink-0 rounded-full p-1 ${cfg.bg}`}>
              <Icon className={`h-4 w-4 ${cfg.color}`} />
            </div>
            <div className="min-w-0 flex-1">
              <Link
                href={`/problems/${sub.problemId}`}
                className="block truncate text-sm font-medium text-gray-900 hover:text-primary-700 font-bengali"
              >
                {sub.problemTitle}
              </Link>
              <p className="text-xs text-gray-400 font-bengali">{catLabel}</p>
            </div>
            <div className="flex-shrink-0 text-right">
              <span className={`text-xs font-semibold font-bengali ${cfg.color}`}>{cfg.label}</span>
              <p className="mt-0.5 text-xs text-gray-400 font-bengali">{formatDateTime(sub.submittedAt)}</p>
            </div>
          </div>
        );
      })}
    </div>
  );
}
