'use client';

import Link from 'next/link';
import { Calendar, Users, ArrowRight } from 'lucide-react';
import type { UpcomingContest } from '@/lib/types/dashboard.types';
import { formatDateTime } from '@/lib/utils/format';
import { toBengaliNumber } from '@/lib/utils/format';

interface UpcomingContestsProps {
  contests: UpcomingContest[];
}

export function UpcomingContests({ contests }: UpcomingContestsProps) {
  if (!contests || contests.length === 0) {
    return (
      <div className="flex h-24 items-center justify-center rounded-lg bg-gray-50">
        <p className="text-sm text-gray-400 font-bengali">কোনো আসন্ন কনটেস্ট নেই</p>
      </div>
    );
  }

  return (
    <div className="space-y-3">
      {contests.slice(0, 2).map((contest) => (
        <div key={contest.id} className="rounded-lg border border-gray-100 bg-gray-50 p-4">
          <div className="flex items-start justify-between gap-2">
            <Link
              href={`/contests/${contest.id}`}
              className="line-clamp-2 text-sm font-bold text-gray-900 hover:text-primary-700 font-bengali"
            >
              {contest.title}
            </Link>
            {contest.isRegistered ? (
              <span className="flex-shrink-0 rounded-full bg-green-100 px-2.5 py-0.5 text-xs font-semibold text-green-700 font-bengali">
                নিবন্ধিত
              </span>
            ) : (
              <Link
                href={`/contests/${contest.id}`}
                className="flex-shrink-0 rounded-full bg-primary-100 px-2.5 py-0.5 text-xs font-semibold text-primary-700 hover:bg-primary-200 font-bengali"
              >
                নিবন্ধন করো
              </Link>
            )}
          </div>
          <div className="mt-2 flex flex-wrap items-center gap-3 text-xs text-gray-500">
            <span className="flex items-center gap-1 font-bengali">
              <Calendar className="h-3.5 w-3.5" />
              {formatDateTime(contest.startTime)}
            </span>
            <span className="flex items-center gap-1 font-bengali">
              <Users className="h-3.5 w-3.5" />
              {toBengaliNumber(contest.registrationCount)} জন
            </span>
          </div>
        </div>
      ))}
      <Link
        href="/contests"
        className="flex items-center justify-center gap-1 text-sm font-medium text-primary-700 hover:text-primary-800 font-bengali"
      >
        সব কনটেস্ট দেখো <ArrowRight className="h-4 w-4" />
      </Link>
    </div>
  );
}
