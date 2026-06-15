'use client';

import Link from 'next/link';
import { ArrowRight } from 'lucide-react';
import type { WeakTopic } from '@/lib/types/dashboard.types';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import { toBengaliNumber } from '@/lib/utils/format';

interface WeakTopicsProps {
  topics: WeakTopic[];
}

export function WeakTopics({ topics }: WeakTopicsProps) {
  if (!topics || topics.length === 0) {
    return (
      <div className="flex h-32 items-center justify-center rounded-lg bg-gray-50">
        <p className="text-sm text-gray-400 font-bengali">কোনো তথ্য নেই</p>
      </div>
    );
  }

  const sorted = [...topics].sort((a, b) => {
    const aScore = a.rating ?? a.accuracy;
    const bScore = b.rating ?? b.accuracy;
    return aScore - bScore;
  });
  const weakest = sorted[0];

  return (
    <div className="space-y-3">
      {sorted.map((topic) => {
        const pct = Math.round(topic.accuracy * 100);
        const label = CATEGORY_LABELS[topic.category as keyof typeof CATEGORY_LABELS] ?? topic.category;
        const isWeakest = topic.category === weakest.category;

        return (
          <div
            key={topic.category}
            className={`rounded-lg p-3 ${isWeakest ? 'border border-red-100 bg-red-50' : 'bg-gray-50'}`}
          >
            <div className="mb-1.5 flex items-center justify-between">
              <span className="text-sm font-medium text-gray-800 font-bengali">{label}</span>
              <span className="text-xs text-gray-500 font-bengali">
                {toBengaliNumber(topic.solved)}/{toBengaliNumber(topic.attempted)}
              </span>
            </div>
            <div className="h-1.5 w-full overflow-hidden rounded-full bg-gray-200">
              <div
                className={`h-full rounded-full transition-all ${
                  pct < 40 ? 'bg-red-500' : pct < 70 ? 'bg-yellow-500' : 'bg-green-500'
                }`}
                style={{ width: `${pct}%` }}
              />
            </div>
            <div className="mt-1.5 flex items-center justify-between">
              <span className="text-xs text-gray-400 font-bengali">{toBengaliNumber(pct)}% সঠিক</span>
              {isWeakest && (
                <Link
                  href={`/problems?category=${topic.category}`}
                  className="flex items-center gap-1 text-xs font-semibold text-primary-700 hover:text-primary-800 font-bengali"
                >
                  এখনই অনুশীলন করো <ArrowRight className="h-3 w-3" />
                </Link>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
}
