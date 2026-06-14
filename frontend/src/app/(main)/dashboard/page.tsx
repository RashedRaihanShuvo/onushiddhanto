'use client';

import { useDashboard, useMyRank } from '@/lib/hooks/useDashboard';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { getRatingInfo } from '@/lib/utils/rating';
import { toBengaliNumber } from '@/lib/utils/format';
import { useAuthStore } from '@/lib/store/auth.store';
import { BookOpen, Trophy, Flame, TrendingUp } from 'lucide-react';

export default function DashboardPage() {
  const { user } = useAuthStore();
  const { data, isLoading } = useDashboard();
  const { data: rankData } = useMyRank();
  const ratingInfo = user ? getRatingInfo(user.rating) : null;

  if (isLoading) return <LoadingSpinner text="ড্যাশবোর্ড লোড হচ্ছে..." />;

  const stats = data?.stats;

  return (
    <div className="space-y-8 animate-fade-in">
      {/* Greeting */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">
          স্বাগতম, {user?.name}!
        </h1>
        {ratingInfo && (
          <p className={`mt-1 text-sm font-semibold font-bengali ${ratingInfo.color}`}>
            রেটিং: {toBengaliNumber(user?.rating ?? 0)} — {ratingInfo.tier}
          </p>
        )}
      </div>

      {/* Stat cards */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {[
          { label: 'সমাধান', value: stats?.totalSolved ?? 0, icon: BookOpen, color: 'text-green-600 bg-green-100' },
          { label: 'বর্তমান রেটিং', value: stats?.currentRating ?? 0, icon: TrendingUp, color: `${ratingInfo?.color} ${ratingInfo?.bgColor}` },
          { label: 'টানা দিন', value: stats?.currentStreak ?? 0, icon: Flame, color: 'text-orange-600 bg-orange-100' },
          { label: 'বৈশ্বিক র‍্যাংক', value: rankData?.rank ?? '-', icon: Trophy, color: 'text-primary-700 bg-primary-100' },
        ].map(({ label, value, icon: Icon, color }) => (
          <div key={label} className="rounded-xl border border-gray-100 bg-white p-5 shadow-sm">
            <div className={`inline-flex h-10 w-10 items-center justify-center rounded-lg ${color}`}>
              <Icon className="h-5 w-5" />
            </div>
            <p className="mt-3 text-2xl font-bold text-gray-900 font-bengali">
              {toBengaliNumber(Number(value))}
            </p>
            <p className="mt-0.5 text-sm text-gray-500 font-bengali">{label}</p>
          </div>
        ))}
      </div>

      <p className="text-sm text-gray-400 font-bengali">
        আরও বিস্তারিত গ্রাফ ও বিশ্লেষণ শীঘ্রই আসছে।
      </p>
    </div>
  );
}
