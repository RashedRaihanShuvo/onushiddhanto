'use client';

import { BookOpen, Trophy, Flame, TrendingUp } from 'lucide-react';
import { useDashboard, useMyRank, useRatingHistory, useWeakTopics } from '@/lib/hooks/useDashboard';
import { getRatingInfo } from '@/lib/utils/rating';
import { useAuthStore } from '@/lib/store/auth.store';
import { StatsCard } from '@/components/dashboard/StatsCard';
import { RatingGraph } from '@/components/dashboard/RatingGraph';
import { CategoryRadar } from '@/components/dashboard/CategoryRadar';
import { WeakTopics } from '@/components/dashboard/WeakTopics';
import { RecentSubmissions } from '@/components/dashboard/RecentSubmissions';
import { UpcomingContests } from '@/components/dashboard/UpcomingContests';
import { RecommendedProblems } from '@/components/problem/RecommendedProblems';
import { toBengaliNumber } from '@/lib/utils/format';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import type { CategoryRating } from '@/lib/types/dashboard.types';

function SectionCard({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
      <h2 className="mb-4 text-sm font-bold text-gray-900 font-bengali">{title}</h2>
      {children}
    </div>
  );
}

function SkeletonStatsCards() {
  return (
    <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
      {Array.from({ length: 4 }).map((_, i) => (
        <div key={i} className="animate-pulse rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <div className="h-10 w-10 rounded-lg bg-gray-200" />
          <div className="mt-3 h-7 w-20 rounded bg-gray-200" />
          <div className="mt-1.5 h-4 w-16 rounded bg-gray-100" />
        </div>
      ))}
    </div>
  );
}

function SkeletonChart() {
  return (
    <div className="animate-pulse rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
      <div className="mb-4 h-5 w-28 rounded bg-gray-200" />
      <div className="h-52 rounded-lg bg-gray-100" />
    </div>
  );
}

function SkeletonSection() {
  return (
    <div className="animate-pulse rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
      <div className="mb-4 h-5 w-24 rounded bg-gray-200" />
      <div className="space-y-2.5">
        {Array.from({ length: 3 }).map((_, i) => (
          <div key={i} className="h-10 rounded-lg bg-gray-100" />
        ))}
      </div>
    </div>
  );
}

export default function DashboardPage() {
  const { user } = useAuthStore();
  const { data, isLoading } = useDashboard();
  const { data: rankData } = useMyRank();
  const { data: ratingHistory, isLoading: isHistoryLoading } = useRatingHistory();
  const { data: weakTopicsData, isLoading: isWeakLoading } = useWeakTopics();

  const ratingInfo = user ? getRatingInfo(user.overallRating ?? 0) : null;
  const stats = data?.stats;

  const categoryRadarData: CategoryRating[] = (data?.categoryStats ?? []).map((cs) => ({
    category: CATEGORY_LABELS[cs.category as keyof typeof CATEGORY_LABELS] ?? cs.category,
    rating: cs.rating ?? Math.round((cs.accuracy ?? 0) * 2000),
    fullMark: 2000,
  }));

  const graphData = Array.isArray(ratingHistory)
    ? ratingHistory
    : (ratingHistory as { ratingHistory?: import('@/lib/types/dashboard.types').RatingPoint[] } | null)?.ratingHistory ?? data?.ratingHistory ?? [];

  const weakData = Array.isArray(weakTopicsData)
    ? weakTopicsData
    : (weakTopicsData as { weakTopics?: import('@/lib/types/dashboard.types').WeakTopic[] } | null)?.weakTopics ?? data?.weakTopics ?? [];

  if (isLoading) {
    return (
      <div className="space-y-6 animate-fade-in">
        <div className="h-8 w-48 animate-pulse rounded bg-gray-200" />
        <SkeletonStatsCards />
        <div className="grid gap-6 lg:grid-cols-2">
          <SkeletonChart />
          <SkeletonChart />
        </div>
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          <SkeletonSection />
          <SkeletonSection />
          <SkeletonSection />
        </div>
        <SkeletonSection />
      </div>
    );
  }

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Greeting */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">
          স্বাগতম, {user?.name}!
        </h1>
        {ratingInfo && (
          <p className={`mt-1 text-sm font-semibold font-bengali ${ratingInfo.color}`}>
            রেটিং: {toBengaliNumber(user?.overallRating ?? 0)} — {ratingInfo.tier}
          </p>
        )}
      </div>

      {/* Top row: stat cards */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatsCard
          label="মোট সমাধান"
          value={stats?.totalSolved ?? 0}
          icon={BookOpen}
          iconBg="bg-green-100"
          iconColor="text-green-600"
        />
        <StatsCard
          label="বর্তমান রেটিং"
          value={stats?.currentRating ?? user?.overallRating ?? 0}
          icon={TrendingUp}
          iconBg={ratingInfo?.bgColor ?? 'bg-gray-100'}
          iconColor={ratingInfo?.color ?? 'text-gray-500'}
          borderColor={ratingInfo?.borderColor}
        />
        <StatsCard
          label="বৈশ্বিক র‍্যাংক"
          value={rankData?.rank ?? 0}
          icon={Trophy}
          iconBg="bg-amber-100"
          iconColor="text-amber-600"
          prefix="#"
        />
        <StatsCard
          label="টানা দিন 🔥"
          value={stats?.currentStreak ?? 0}
          icon={Flame}
          iconBg="bg-orange-100"
          iconColor="text-orange-600"
          suffix=" দিন"
        />
      </div>

      {/* Middle row: charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <h2 className="mb-4 text-sm font-bold text-gray-900 font-bengali">রেটিং উন্নতি</h2>
          {isHistoryLoading ? (
            <div className="h-52 animate-pulse rounded-lg bg-gray-100" />
          ) : (
            <RatingGraph data={graphData} />
          )}
        </div>

        <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <h2 className="mb-4 text-sm font-bold text-gray-900 font-bengali">বিভাগ অনুযায়ী দক্ষতা</h2>
          <CategoryRadar data={categoryRadarData} />
        </div>
      </div>

      {/* Bottom row: analysis sections */}
      <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        <SectionCard title="দুর্বল বিভাগ">
          {isWeakLoading ? (
            <div className="space-y-2">
              {Array.from({ length: 3 }).map((_, i) => (
                <div key={i} className="h-10 animate-pulse rounded-lg bg-gray-100" />
              ))}
            </div>
          ) : (
            <WeakTopics topics={weakData} />
          )}
        </SectionCard>

        <SectionCard title="সাম্প্রতিক সাবমিশন">
          <RecentSubmissions submissions={data?.recentSubmissions ?? []} />
        </SectionCard>

        <SectionCard title="আসন্ন কনটেস্ট">
          <UpcomingContests contests={data?.upcomingContests ?? []} />
        </SectionCard>
      </div>

      {/* Recommended problems — full width */}
      <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
        <RecommendedProblems />
      </div>
    </div>
  );
}
