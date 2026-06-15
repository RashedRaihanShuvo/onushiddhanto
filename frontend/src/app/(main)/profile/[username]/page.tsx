'use client';

import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/api/axios';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { getRatingInfo } from '@/lib/utils/rating';
import { toBengaliNumber, formatDate } from '@/lib/utils/format';
import { CATEGORY_LABELS } from '@/lib/types/problem.types';
import type { UserProfile } from '@/lib/types/dashboard.types';
import { BookOpen, Trophy, Flame, Building2, GraduationCap } from 'lucide-react';

function Avatar({ name, ratingInfo }: { name: string; ratingInfo: ReturnType<typeof getRatingInfo> }) {
  const initials = name
    .split(' ')
    .map((w) => w[0])
    .slice(0, 2)
    .join('')
    .toUpperCase();

  return (
    <div
      className={`flex h-16 w-16 items-center justify-center rounded-full text-xl font-bold ${ratingInfo.bgColor} ${ratingInfo.color}`}
    >
      {initials || '?'}
    </div>
  );
}

function ContestHistoryTable({ history }: { history: NonNullable<UserProfile['contestHistory']> }) {
  if (!history.length) {
    return <p className="py-6 text-center text-sm text-gray-400 font-bengali">কোনো কনটেস্ট ইতিহাস নেই</p>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-gray-100 text-left text-xs text-gray-500">
            <th className="pb-2 font-semibold font-bengali">কনটেস্ট</th>
            <th className="pb-2 font-semibold text-center font-bengali">র‍্যাংক</th>
            <th className="pb-2 font-semibold text-center font-bengali">পরিবর্তন</th>
            <th className="pb-2 font-semibold text-center font-bengali">নতুন রেটিং</th>
            <th className="pb-2 font-semibold text-right font-bengali">তারিখ</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-50">
          {history.map((entry) => {
            const isPositive = entry.ratingChange >= 0;
            return (
              <tr key={entry.contestId} className="text-gray-700">
                <td className="py-3 pr-4 font-medium text-gray-900 font-bengali max-w-[180px] truncate">
                  {entry.contestTitle}
                </td>
                <td className="py-3 text-center font-bengali">
                  #{toBengaliNumber(entry.rank)}
                </td>
                <td className={`py-3 text-center font-semibold font-bengali ${isPositive ? 'text-green-600' : 'text-red-500'}`}>
                  {isPositive ? '+' : ''}{toBengaliNumber(entry.ratingChange)}
                </td>
                <td className={`py-3 text-center font-bold font-bengali ${getRatingInfo(entry.newRating).color}`}>
                  {toBengaliNumber(entry.newRating)}
                </td>
                <td className="py-3 text-right text-xs text-gray-400 font-bengali">
                  {formatDate(entry.participationDate)}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

function CategoryStatsGrid({ stats }: { stats: NonNullable<UserProfile['categoryStats']> }) {
  if (!stats.length) return null;

  return (
    <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
      {stats.map((cs) => {
        const label = CATEGORY_LABELS[cs.category as keyof typeof CATEGORY_LABELS] ?? cs.category;
        const pct = Math.round(cs.accuracy * 100);
        return (
          <div key={cs.category} className="rounded-lg border border-gray-100 bg-gray-50 p-3 text-center">
            <p className="text-lg font-bold text-gray-900 font-bengali">{toBengaliNumber(cs.solved)}</p>
            <p className="mt-0.5 text-xs text-gray-500 font-bengali leading-tight">{label}</p>
            <div className="mt-2 h-1 w-full overflow-hidden rounded-full bg-gray-200">
              <div
                className={`h-full rounded-full ${pct < 40 ? 'bg-red-400' : pct < 70 ? 'bg-yellow-400' : 'bg-green-500'}`}
                style={{ width: `${pct}%` }}
              />
            </div>
            <p className="mt-1 text-xs text-gray-400 font-bengali">{toBengaliNumber(pct)}%</p>
          </div>
        );
      })}
    </div>
  );
}

export default function ProfilePage({ params }: { params: { username: string } }) {
  const { data: profile, isLoading } = useQuery<UserProfile>({
    queryKey: ['profile', params.username],
    queryFn: () => apiClient.get(`/profile/${params.username}`).then((r) => r.data),
  });

  if (isLoading) return <LoadingSpinner text="প্রোফাইল লোড হচ্ছে..." />;
  if (!profile) {
    return (
      <p className="py-16 text-center font-bengali text-gray-500">প্রোফাইল পাওয়া যায়নি।</p>
    );
  }

  const ratingInfo = getRatingInfo(profile.rating ?? 0);

  return (
    <div className="mx-auto max-w-3xl space-y-6 animate-fade-in">
      {/* Header */}
      <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        <div className="flex items-start gap-5">
          <Avatar name={profile.name} ratingInfo={ratingInfo} />
          <div className="flex-1 min-w-0">
            <h1 className="text-xl font-bold text-gray-900 font-bengali">{profile.name}</h1>
            <p className="text-sm text-gray-400">@{profile.username}</p>

            <div className="mt-2 flex flex-wrap gap-3 text-sm text-gray-500">
              {profile.institution && (
                <span className="flex items-center gap-1 font-bengali">
                  <Building2 className="h-3.5 w-3.5" />
                  {profile.institution}
                </span>
              )}
              {profile.grade && (
                <span className="flex items-center gap-1 font-bengali">
                  <GraduationCap className="h-3.5 w-3.5" />
                  {profile.grade}
                </span>
              )}
            </div>

            {profile.bio && (
              <p className="mt-2 text-sm text-gray-600 font-bengali">{profile.bio}</p>
            )}

            <div className="mt-3">
              <span
                className={`inline-block rounded-full px-3 py-1 text-sm font-bold font-bengali ${ratingInfo.bgColor} ${ratingInfo.color}`}
              >
                {toBengaliNumber(profile.rating ?? 0)} — {ratingInfo.tier}
              </span>
            </div>
          </div>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4">
        {[
          { label: 'সমাধান', value: profile.totalSolved ?? 0, icon: BookOpen },
          { label: 'সর্বোচ্চ রেটিং', value: profile.maxRating ?? profile.rating ?? 0, icon: Trophy },
          { label: 'দীর্ঘতম ধারা', value: profile.longestStreak ?? 0, icon: Flame },
        ].map(({ label, value, icon: Icon }) => (
          <div key={label} className="rounded-xl border border-gray-100 bg-white p-4 text-center shadow-sm">
            <Icon className="mx-auto mb-2 h-5 w-5 text-gray-400" />
            <p className="text-xl font-bold text-gray-900 font-bengali">{toBengaliNumber(value)}</p>
            <p className="mt-0.5 text-xs text-gray-500 font-bengali">{label}</p>
          </div>
        ))}
      </div>

      {/* Category stats */}
      {profile.categoryStats && profile.categoryStats.length > 0 && (
        <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
          <h2 className="mb-4 text-sm font-bold text-gray-900 font-bengali">বিভাগ অনুযায়ী সমাধান</h2>
          <CategoryStatsGrid stats={profile.categoryStats} />
        </div>
      )}

      {/* Contest history */}
      <div className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
        <h2 className="mb-4 text-sm font-bold text-gray-900 font-bengali">কনটেস্ট ইতিহাস</h2>
        <ContestHistoryTable history={profile.contestHistory ?? []} />
      </div>
    </div>
  );
}
