'use client';

import { useQuery } from '@tanstack/react-query';
import { apiClient } from '@/lib/api/axios';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { getRatingInfo } from '@/lib/utils/rating';
import { toBengaliNumber, formatDate } from '@/lib/utils/format';
import { BookOpen, Trophy, Flame } from 'lucide-react';

export default function ProfilePage({ params }: { params: { username: string } }) {
  const { data: profile, isLoading } = useQuery({
    queryKey: ['profile', params.username],
    queryFn: () => apiClient.get(`/profile/${params.username}`).then((r) => r.data),
  });

  if (isLoading) return <LoadingSpinner text="প্রোফাইল লোড হচ্ছে..." />;
  if (!profile) return <p className="font-bengali text-gray-500 text-center py-16">প্রোফাইল পাওয়া যায়নি।</p>;

  const ratingInfo = getRatingInfo(profile.rating ?? 0);

  return (
    <div className="max-w-3xl mx-auto space-y-6 animate-fade-in">
      {/* Header card */}
      <div className="rounded-xl border border-gray-100 bg-white p-6 shadow-sm">
        <div className="flex items-start gap-5">
          <div className={`flex h-16 w-16 items-center justify-center rounded-full text-2xl font-bold ${ratingInfo.bgColor} ${ratingInfo.color}`}>
            {profile.name?.[0] ?? '?'}
          </div>
          <div className="flex-1">
            <h1 className="text-xl font-bold text-gray-900 font-bengali">{profile.name}</h1>
            <p className="text-sm text-gray-400 font-bengali">@{profile.username}</p>
            {profile.bio && <p className="mt-2 text-sm text-gray-600 font-bengali">{profile.bio}</p>}
            <div className="mt-3 flex items-center gap-2">
              <span className={`rounded-full px-3 py-0.5 text-sm font-bold ${ratingInfo.bgColor} ${ratingInfo.color} font-bengali`}>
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
          { label: 'টানা দিন', value: profile.longestStreak ?? 0, icon: Flame },
        ].map(({ label, value, icon: Icon }) => (
          <div key={label} className="rounded-xl border border-gray-100 bg-white p-4 shadow-sm text-center">
            <Icon className="h-5 w-5 mx-auto mb-2 text-gray-400" />
            <p className="text-xl font-bold text-gray-900 font-bengali">{toBengaliNumber(value)}</p>
            <p className="text-xs text-gray-500 font-bengali mt-0.5">{label}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
