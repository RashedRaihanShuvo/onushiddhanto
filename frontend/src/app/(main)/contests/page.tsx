'use client';

import { useContests } from '@/lib/hooks/useContest';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { EmptyState } from '@/components/shared/EmptyState';
import { formatDateTime, formatDuration } from '@/lib/utils/format';
import Link from 'next/link';
import { Clock, Users, Trophy } from 'lucide-react';

const statusLabel: Record<string, { label: string; color: string }> = {
  SCHEDULED: { label: 'আসন্ন',       color: 'bg-blue-100 text-blue-700'   },
  LIVE:      { label: 'লাইভ',        color: 'bg-red-100 text-red-700 animate-pulse-slow' },
  ENDED:     { label: 'শেষ হয়েছে',  color: 'bg-gray-100 text-gray-600'   },
  RATED:     { label: 'রেটেড',       color: 'bg-purple-100 text-purple-700' },
  DRAFT:     { label: 'ড্রাফট',      color: 'bg-yellow-100 text-yellow-700' },
};

export default function ContestsPage() {
  const { data, isLoading } = useContests();

  return (
    <div className="space-y-6 animate-fade-in">
      <h1 className="text-2xl font-bold text-gray-900 font-bengali">প্রতিযোগিতা</h1>

      {isLoading ? (
        <LoadingSpinner text="প্রতিযোগিতা লোড হচ্ছে..." />
      ) : !data?.content?.length ? (
        <EmptyState title="কোনো প্রতিযোগিতা নেই" description="শীঘ্রই নতুন প্রতিযোগিতা আসছে।" />
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {data.content.map((contest) => {
            const status = statusLabel[contest.status] ?? statusLabel.DRAFT;
            return (
              <Link
                key={contest.id}
                href={`/contests/${contest.id}`}
                className="group rounded-xl border border-gray-100 bg-white p-6 shadow-sm hover:shadow-md transition-all hover:-translate-y-0.5"
              >
                <div className="flex items-start justify-between mb-3">
                  <Trophy className="h-5 w-5 text-secondary-500 mt-0.5 flex-shrink-0" />
                  <span className={`rounded-full px-3 py-0.5 text-xs font-semibold font-bengali ${status.color}`}>
                    {status.label}
                  </span>
                </div>
                <h3 className="text-base font-bold text-gray-900 group-hover:text-primary-700 font-bengali mb-2">
                  {contest.title}
                </h3>
                <p className="text-xs text-gray-500 font-bengali mb-4 line-clamp-2">{contest.description}</p>
                <div className="space-y-1.5 text-xs text-gray-400 font-bengali">
                  <div className="flex items-center gap-1.5">
                    <Clock className="h-3.5 w-3.5" />
                    <span>{formatDateTime(contest.startTime)}</span>
                  </div>
                  <div className="flex items-center gap-1.5">
                    <Users className="h-3.5 w-3.5" />
                    <span>{contest.registrationCount} জন নিবন্ধিত</span>
                  </div>
                </div>
              </Link>
            );
          })}
        </div>
      )}
    </div>
  );
}
