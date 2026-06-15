'use client';

import Link from 'next/link';
import { Clock, Users, Trophy } from 'lucide-react';
import { formatDateTime, formatDuration, toBengaliNumber } from '@/lib/utils/format';
import { LiveTimer } from './LiveTimer';
import type { ContestSummary } from '@/lib/types/contest.types';

interface Props {
  contest: ContestSummary;
}

const STATUS_CONFIG = {
  SCHEDULED: { label: 'আসন্ন',   badge: 'bg-blue-100 text-blue-700',     pulse: false },
  LIVE:      { label: 'লাইভ',    badge: 'bg-red-100 text-red-700',       pulse: true  },
  ENDED:     { label: 'সমাপ্ত',  badge: 'bg-gray-100 text-gray-600',     pulse: false },
  RATED:     { label: 'রেটেড',   badge: 'bg-purple-100 text-purple-700', pulse: false },
  DRAFT:     { label: 'ড্রাফট',  badge: 'bg-yellow-100 text-yellow-700', pulse: false },
} as const;

export function ContestCard({ contest }: Props) {
  const cfg = STATUS_CONFIG[contest.status] ?? STATUS_CONFIG.DRAFT;
  const isLive = contest.status === 'LIVE';
  const isUpcoming = contest.status === 'SCHEDULED';

  return (
    <Link
      href={`/contests/${contest.id}`}
      className="group flex flex-col rounded-xl border border-gray-100 bg-white p-6 shadow-sm hover:shadow-md transition-all hover:-translate-y-0.5"
    >
      {/* Status badge */}
      <div className="flex items-start justify-between mb-3">
        <Trophy className="h-5 w-5 text-secondary-500 mt-0.5 flex-shrink-0" />
        <span
          className={`rounded-full px-3 py-0.5 text-xs font-semibold font-bengali flex items-center gap-1.5 ${cfg.badge} ${cfg.pulse ? 'animate-pulse' : ''}`}
        >
          {isLive && <span className="h-1.5 w-1.5 rounded-full bg-red-500 inline-block" />}
          {cfg.label}
        </span>
      </div>

      {/* Title & description */}
      <h3 className="text-base font-bold text-gray-900 group-hover:text-primary-700 font-bengali mb-1.5 line-clamp-2">
        {contest.title}
      </h3>
      {contest.descriptionBangla && (
        <p className="text-xs text-gray-500 font-bengali mb-3 line-clamp-2 flex-1">
          {contest.descriptionBangla}
        </p>
      )}

      {/* Live countdown inline */}
      {isLive && (
        <div className="mb-3 rounded-lg bg-red-50 border border-red-100 px-3 py-2 flex items-center justify-between">
          <span className="text-xs text-red-500 font-bengali font-medium">বাকি সময়</span>
          <LiveTimer endTime={contest.endTime} size="sm" />
        </div>
      )}

      {/* Meta info */}
      <div className="space-y-1.5 text-xs text-gray-400 font-bengali mb-4">
        <div className="flex items-center gap-1.5">
          <Clock className="h-3.5 w-3.5 flex-shrink-0" />
          <span>{formatDateTime(contest.startTime)}</span>
        </div>
        <div className="flex items-center gap-1.5">
          <Clock className="h-3.5 w-3.5 flex-shrink-0" />
          <span>{formatDuration(contest.startTime, contest.endTime)}</span>
        </div>
        <div className="flex items-center gap-1.5">
          <Users className="h-3.5 w-3.5 flex-shrink-0" />
          <span>{toBengaliNumber(contest.totalRegistered)} জন নিবন্ধিত</span>
        </div>
      </div>

      {/* CTA */}
      <div className="pt-3 border-t border-gray-100">
        <span
          className={`text-xs font-semibold font-bengali ${
            isLive ? 'text-red-600' : isUpcoming ? 'text-blue-600' : 'text-gray-400'
          }`}
        >
          {isLive ? 'যোগ দিন →' : isUpcoming ? 'নিবন্ধন করুন →' : 'ফলাফল দেখুন →'}
        </span>
      </div>
    </Link>
  );
}
