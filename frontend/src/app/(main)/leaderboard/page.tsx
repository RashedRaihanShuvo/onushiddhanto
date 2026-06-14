'use client';

import { useLeaderboard, useMyRank } from '@/lib/hooks/useDashboard';
import { LoadingSpinner } from '@/components/shared/LoadingSpinner';
import { getRatingInfo } from '@/lib/utils/rating';
import { toBengaliNumber } from '@/lib/utils/format';
import Link from 'next/link';
import { useAuthStore } from '@/lib/store/auth.store';

export default function LeaderboardPage() {
  const { data, isLoading } = useLeaderboard();
  const { data: myRank } = useMyRank();
  const { user } = useAuthStore();

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900 font-bengali">বৈশ্বিক র‍্যাংকিং</h1>
        {myRank && (
          <div className="rounded-lg bg-primary-50 border border-primary-200 px-4 py-2 text-sm font-bengali text-primary-700">
            তোমার অবস্থান: <span className="font-bold">#{toBengaliNumber(myRank.rank)}</span>
          </div>
        )}
      </div>

      {isLoading ? (
        <LoadingSpinner text="লিডারবোর্ড লোড হচ্ছে..." />
      ) : (
        <div className="rounded-xl border border-gray-100 bg-white shadow-sm overflow-hidden">
          <table className="w-full text-sm font-bengali">
            <thead className="bg-gray-50 border-b border-gray-100">
              <tr className="text-left text-xs text-gray-500">
                <th className="px-5 py-3">র‍্যাংক</th>
                <th className="px-5 py-3">ব্যবহারকারী</th>
                <th className="px-5 py-3 text-right">রেটিং</th>
                <th className="px-5 py-3 text-right hidden sm:table-cell">সমাধান</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {(data ?? []).map((entry) => {
                const info = getRatingInfo(entry.rating);
                const isMe = user?.userId === entry.userId;
                return (
                  <tr
                    key={entry.userId}
                    className={`hover:bg-gray-50 transition-colors ${isMe ? 'bg-primary-50' : ''}`}
                  >
                    <td className="px-5 py-3.5">
                      {entry.rank <= 3 ? (
                        <span className="text-lg">
                          {entry.rank === 1 ? '🥇' : entry.rank === 2 ? '🥈' : '🥉'}
                        </span>
                      ) : (
                        <span className="font-bold text-gray-500">{toBengaliNumber(entry.rank)}</span>
                      )}
                    </td>
                    <td className="px-5 py-3.5">
                      <Link href={`/profile/${entry.username}`} className="flex items-center gap-2 hover:text-primary-700 group">
                        <div className={`flex h-8 w-8 items-center justify-center rounded-full text-xs font-bold ${info.bgColor} ${info.color}`}>
                          {entry.name[0]}
                        </div>
                        <div>
                          <p className="font-medium text-gray-900 group-hover:text-primary-700">
                            {entry.name}
                            {isMe && <span className="ml-2 text-xs text-primary-600">(তুমি)</span>}
                          </p>
                          <p className="text-xs text-gray-400">@{entry.username}</p>
                        </div>
                      </Link>
                    </td>
                    <td className="px-5 py-3.5 text-right">
                      <span className={`font-bold ${info.color}`}>{toBengaliNumber(entry.rating)}</span>
                      <span className={`ml-2 text-xs ${info.color}`}>{info.tier}</span>
                    </td>
                    <td className="px-5 py-3.5 text-right hidden sm:table-cell text-gray-500">
                      {toBengaliNumber(entry.solvedCount)}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
